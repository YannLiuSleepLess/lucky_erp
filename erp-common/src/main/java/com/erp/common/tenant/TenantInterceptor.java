package com.erp.common.tenant;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;

/**
 * 租户拦截器
 * 从请求头中提取租户ID（Long型主键）并设置到上下文中
 * 注意：APISIX网关已将租户customId转换为数据库主键ID
 * 确保在请求完成后（包括异常情况）清理上下文
 */
@Slf4j
@Component
public class TenantInterceptor implements HandlerInterceptor {

    private static final String TENANT_ID_HEADER = "X-Tenant-Id";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String tenantIdStr = request.getHeader(TENANT_ID_HEADER);
        String uri = request.getRequestURI();

        // 对于需要租户隔离的接口，强制要求租户ID
        if (requiresTenantIsolation(uri)) {
            if (tenantIdStr == null || tenantIdStr.isEmpty()) {
                log.warn("缺少租户ID, URI: {}", uri);
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                try {
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"code\":400,\"message\":\"缺少租户ID\"}");
                } catch (IOException e) {
                    log.error("写入响应失败", e);
                }
                return false;
            }

            try {
                // APISIX已将customId转换为Long型tenantId，直接解析使用
                Long tenantId = Long.parseLong(tenantIdStr.trim());

                // 设置租户ID到上下文（用于MyBatis-Plus多租户插件）
                TenantContextHolder.setTenantId(tenantId);

                log.debug("从请求头设置租户ID: {}, URI: {}", tenantId, uri);
            } catch (NumberFormatException e) {
                log.error("租户ID格式错误: {}, URI: {}", tenantIdStr, uri, e);
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                try {
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"code\":400,\"message\":\"无效的租户ID格式\"}");
                } catch (IOException ex) {
                    log.error("写入响应失败", ex);
                }
                return false;
            }
        } else {
            // 不需要租户隔离的接口（如登录、注册等），可选设置租户ID
            if (tenantIdStr != null && !tenantIdStr.isEmpty()) {
                try {
                    Long tenantId = Long.parseLong(tenantIdStr.trim());
                    TenantContextHolder.setTenantId(tenantId);
                    log.debug("从请求头设置租户ID（可选）: {}, URI: {}", tenantId, uri);
                } catch (NumberFormatException e) {
                    log.warn("无效的租户ID格式（已忽略）: {}, URI: {}", tenantIdStr, uri);
                }
            }
        }

        return true;
    }

    /**
     * 判断请求是否需要租户隔离
     */
    private boolean requiresTenantIsolation(String uri) {
        // 排除公开接口、健康检查端点、认证中心接口和API文档
        return !uri.startsWith("/api/auth/")  // 所有认证中心接口不需要租户ID（支持跨租户操作）
                && !uri.startsWith("/actuator")
                && !uri.startsWith("/health")
                && !uri.contains("/swagger")  // 包含 /swagger 的所有路径（适配不同 context-path）
                && !uri.contains("/v3/api-docs")  // 包含 /v3/api-docs 的所有路径
                && !uri.endsWith("/doc.html")  // Knife4j 文档页面（适配不同 context-path）
                && !uri.contains("/webjars/");  // Swagger UI 静态资源（CSS/JS等）
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        // 无论是否发生异常，都必须清理上下文
        try {
            TenantContextHolder.clear();
            log.debug("请求完成，清理租户上下文, URI: {}, 异常: {}", request.getRequestURI(), ex != null ? ex.getMessage() : "无");
        } catch (IllegalStateException e) {
            log.debug("清理租户上下文时不在Web请求上下文中");
        }
    }
}
