package com.erp.auth.domain.service.impl;

import com.erp.auth.domain.entity.Tenant;
import com.erp.auth.domain.entity.User;
import com.erp.auth.domain.repository.TenantRepository;
import com.erp.auth.domain.repository.UserRepository;
import com.erp.auth.domain.service.AuthDomainService;
import com.erp.auth.domain.service.PasswordEncoder;
import com.erp.auth.domain.service.TokenProvider;
import com.erp.common.tenant.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 认证领域服务
 * 负责用户认证和Token管理的核心业务逻辑
 *
 * @author ERP Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthDomainServiceImpl implements AuthDomainService {

    private final UserRepository userRepository;
    private final TenantRepository tenantRepository;
    private final TokenProvider tokenProvider;
    private final PasswordEncoder passwordEncoder;

    /**
     * 用户认证（带租户ID）
     * 先根据租户自定义ID设置租户上下文，再进行认证
     *
     * @param account        账号
     * @param password       明文密码
     * @param tenantCustomId 租户自定义ID（如：TENANT001）
     * @return 认证通过的用户实体，失败返回null
     */
    @Override
    public User authenticate(String account, String password, String tenantCustomId) {
        log.debug("用户认证请求,account:{},tenantCustomId:{}", account, tenantCustomId);

        // 1. 验证租户ID
        if (tenantCustomId == null || tenantCustomId.isEmpty()) {
            log.warn("登录失败:缺少租户ID,account:{}", account);
            return null;
        }

        // 2. 根据租户自定义ID查询租户
        Tenant tenant = tenantRepository.findByCustomId(tenantCustomId);
        if (tenant == null) {
            log.warn("租户不存在,tenantCustomId:{}", tenantCustomId);
            return null;
        }

        // 3. 检查租户状态
        if (!tenant.isValid()) {
            log.warn("租户已被禁用,tenantCustomId:{}", tenantCustomId);
            return null;
        }

        // 4. 设置租户上下文（这样MyBatis Plus会自动添加tenant_id条件）
        TenantContextHolder.setTenantId(tenant.getId());

        try {
            // 5. 查询用户（会自动带上tenant_id条件）
            User user = userRepository.findByAccount(account);
            if (user == null) {
                log.warn("用户不存在,account:{},tenantId:{}", account, tenant.getId());
                return null;
            }

            // 6. 验证密码
            String encodedPassword = user.getLoginInfo().getPassword();
            if (!passwordEncoder.matches(password, encodedPassword)) {
                log.warn("密码错误,account:{},tenantId:{}", account, tenant.getId());
                return null;
            }

            log.info("用户认证成功,userId:{},account:{},tenantId:{}", user.getId(), account, tenant.getId());
            return user;
        } finally {
            // 7. 清除租户上下文（避免影响后续操作）
            TenantContextHolder.clear();
        }
    }

    /**
     * 生成Token
     *
     * @param user 用户实体
     * @return JWT Token字符串
     */
    @Override
    public String generateToken(User user) {
        return tokenProvider.generateToken(user);
    }

    /**
     * 验证Token
     *
     * @param token JWT Token字符串
     * @return 是否有效
     */
    @Override
    public boolean validateToken(String token) {
        return tokenProvider.validateToken(token);
    }
}
