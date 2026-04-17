package com.erp.auth.config;

import com.erp.auth.domain.entity.valueobject.TenantUserValidationResult;
import com.erp.auth.domain.repository.TenantRepository;
import com.erp.common.tenant.TenantContextHolder;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/**
 * Spring Security配置类
 * 在云原生架构下,JWT验证已移至APISIX网关层,后端服务只负责租户验证和用户上下文设置
 *
 * @author ERP Team
 */
@Slf4j
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final TenantRepository tenantRepository;
    private final StringRedisTemplate redisTemplate;

    /**
     * 配置安全过滤链
     * 注意: JWT验证已由APISIX网关完成,这里只需要设置用户认证上下文
     *
     * @param http HttpSecurity配置对象
     * @return SecurityFilterChain
     * @throws Exception 配置异常
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf().disable()
                .authorizeRequests()
                // 由于配置了 context-path: /api/auth,这里的匹配路径不需要再写 /api/auth 前缀
                .requestMatchers("/login").permitAll()
                .requestMatchers("/refresh-token").permitAll()  // Token刷新接口允许匿名访问(由网关验证)
                .requestMatchers("/tenant/**").permitAll()  // 租户管理接口允许匿名访问
                .requestMatchers("/user/**").permitAll()  // 用户接口允许访问（TODO: 后续添加权限控制）
                // Knife4j / Swagger UI 公开访问
                .requestMatchers("/doc.html").permitAll()
                .requestMatchers("/swagger-ui.html").permitAll()
                .requestMatchers("/swagger-ui/**").permitAll()
                .requestMatchers("/v3/api-docs/**").permitAll()
                .requestMatchers("/webjars/**").permitAll()
                .anyRequest().authenticated()
                .and()
                .addFilterBefore(new GatewayUserContextFilter(), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * 网关用户上下文过滤器（优化版：单次查询完成验证）
     * 从APISIX网关传递的请求头中提取用户信息，通过单次JOIN查询完成租户和用户验证
     */
    public class GatewayUserContextFilter extends OncePerRequestFilter {

        @Override
        protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
            try {
                // 从请求头获取网关传递的用户信息
                String userIdStr = request.getHeader("X-User-Id");
                String tenantIdStr = request.getHeader("X-Tenant-Id");
                String account = request.getHeader("X-User-Account");

                // 如果请求头中没有用户信息，说明是公开接口，直接放行
                if (userIdStr == null || tenantIdStr == null) {
                    log.debug("公开接口，跳过用户上下文设置, URI: {}", request.getRequestURI());
                    filterChain.doFilter(request, response);
                    return;
                }

                Long userId = Long.parseLong(userIdStr);
                Long tenantId = Long.parseLong(tenantIdStr);

                log.debug("从网关获取用户信息 - userId: {}, tenantId: {}, account: {}, URI: {}",
                        userId, tenantId, account, request.getRequestURI());

                // 【优化点】单次查询完成：租户验证 + 用户验证 + 归属验证 + 角色获取
                TenantUserValidationResult validationResult =
                        tenantRepository.validateTenantAndUser(userId, tenantId);

                if (validationResult == null) {
                    // 情况1：用户不存在或租户不匹配 -> 缓存空值防穿透并拒绝
                    cacheNullValue(userId, tenantId);
                    log.warn("联合验证失败：用户不存在或无权访问该租户 - userId: {}, tenantId: {}",
                            userId, tenantId);
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"code\":403,\"message\":\"无权访问该租户\"}");
                    return;
                }

                // 检查租户状态
                if (validationResult.getTenantStatus() == null || validationResult.getTenantStatus() != 1) {
                    cacheNullValue(userId, tenantId);
                    log.warn("租户已被禁用 - tenantId: {}, status: {}",
                            tenantId, validationResult.getTenantStatus());
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"code\":403,\"message\":\"租户已被禁用\"}");
                    return;
                }

                // 检查用户状态
                if (validationResult.getUserStatus() != null && validationResult.getUserStatus() != 1) {
                    log.warn("用户已被禁用 - userId: {}, status: {}",
                            userId, validationResult.getUserStatus());
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"code\":401,\"message\":\"用户已被禁用\"}");
                    return;
                }

                // 验证通过，设置租户上下文
                TenantContextHolder.setTenantId(tenantId);
                log.debug("租户上下文已设置, userId: {}, tenantId: {}", userId, tenantId);

                // 解析角色并构建权限列表
                List<String> roleCodes = parseRoleCodes(validationResult.getRoleCodes());

                // 【关键优化】只有当用户有真实角色时，才写入 Redis 缓存
                // 如果 roleCodes 为空，说明用户还没配角色，此时不写缓存，确保下次请求能重新查库获取最新配置
                if (!roleCodes.isEmpty()) {
                    String key = "auth:user:roles:" + userId + ":" + tenantId;
                    long expireTime = 1800 + ThreadLocalRandom.current().nextInt(300); // 30min + 随机
                    redisTemplate.opsForValue().set(key, String.join(",", roleCodes), expireTime, java.util.concurrent.TimeUnit.SECONDS);
                    log.debug("用户角色已缓存: userId={}, roles={}", userId, roleCodes);
                }

                List<SimpleGrantedAuthority> authorities = roleCodes.stream()
                        .map(code -> new SimpleGrantedAuthority("ROLE_" + code))
                        .collect(Collectors.toList());

                // 创建Spring Security的Authentication对象并设置到SecurityContext
                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                        userId,
                        null,
                        authorities
                );
                SecurityContextHolder.getContext().setAuthentication(authentication);
                log.debug("Spring Security认证已设置, userId: {}, roles: {}", userId, roleCodes);

                // 继续执行过滤器链
                filterChain.doFilter(request, response);

            } catch (NumberFormatException e) {
                log.error("用户ID或租户ID格式错误", e);
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":400,\"message\":\"用户ID或租户ID格式错误\"}");
            } catch (IOException e) {
                log.error("响应写入失败", e);
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            } catch (RuntimeException e) {
                log.error("网关用户上下文设置异常", e);
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":500,\"message\":\"服务器内部错误\"}");
            } finally {
                // 不清理租户上下文，交给TenantInterceptor统一清理
                log.debug("GatewayUserContextFilter执行完成, URI: {}", request.getRequestURI());
            }
        }

        /**
         * 解析角色字符串为列表
         */
        private List<String> parseRoleCodes(String roleCodesStr) {
            if (roleCodesStr == null || roleCodesStr.isEmpty()) {
                return Collections.emptyList();
            }
            return Arrays.stream(roleCodesStr.split(","))
                    .filter(code -> !code.isEmpty())
                    .collect(Collectors.toList());
        }

        /**
         * 缓存空值以防止穿透 (5分钟)
         */
        private void cacheNullValue(Long userId, Long tenantId) {
            String key = "auth:user:roles:" + userId + ":" + tenantId;
            redisTemplate.opsForValue().set(key, "NULL", 5, java.util.concurrent.TimeUnit.MINUTES);
        }
    }
}
