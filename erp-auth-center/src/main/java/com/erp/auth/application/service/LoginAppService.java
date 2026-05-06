package com.erp.auth.application.service;

import com.erp.auth.domain.dto.LoginDTO;
import com.erp.auth.domain.entity.Role;
import com.erp.auth.domain.entity.User;
import com.erp.auth.domain.repository.LoginAttemptRepository;
import com.erp.auth.domain.repository.MenuRepository;
import com.erp.auth.domain.repository.RoleRepository;
import com.erp.auth.domain.repository.UserRepository;
import com.erp.auth.domain.service.AuthDomainService;
import com.erp.auth.exception.AuthErrorCodeEnum;
import com.erp.auth.infrastructure.config.JwtTokenProvider;
import com.erp.common.exception.BusinessException;
import com.erp.common.tenant.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 登录应用服务
 * 负责用户登录认证的业务流程编排,生成Access Token和Refresh Token
 *
 * @author ERP Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LoginAppService {

    /**
     * 登录失败锁定时间（秒）
     */
    private static final long LOGIN_LOCK_SECONDS = 300;
    /**
     * 登录失败最大次数
     */
    private static final int LOGIN_MAX_FAIL_COUNT = 5;

    private final AuthDomainService authDomainService;
    private final JwtTokenProvider tokenProvider;
    private final CaptchaAppService captchaAppService;
    private final LoginAttemptRepository loginAttemptRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final MenuRepository menuRepository;

    /**
     * 用户登录
     * 验证账号和密码，生成JWT Access Token和Refresh Token
     *
     * @param dto 登录信息，包含账号和密码
     * @return 登录结果，包含Token和用户信息；认证失败返回null
     */
    public Map<String, Object> login(LoginDTO dto) {
        log.info("用户登录请求,account:{},tenantCustomId:{}", dto.getAccount(), dto.getTenantCustomId());

        // 1. 检查登录失败次数（防刷）
        checkLoginFailCount(dto.getAccount());

        // 2. 校验验证码
        captchaAppService.validateCaptcha(dto.getCaptchaId(), dto.getCaptchaCode());

        // 3. 认证用户
        User user = authDomainService.authenticate(dto.getAccount(), dto.getPassword(), dto.getTenantCustomId());
        if (user == null) {
            log.warn("登录失败:账号或密码错误,account:{}", dto.getAccount());
            // 记录登录失败次数
            recordLoginFail(dto.getAccount());
            return null;
        }

        // 4. 登录成功，清除失败计数
        clearLoginFailCount(dto.getAccount());

        // 5. 重新设置租户上下文（用于后续查询角色和权限）
        Long tenantId = user.getTenantId();
        TenantContextHolder.setTenantId(tenantId);
        log.debug("设置租户上下文,tenantId:{}", tenantId);

        try {
            // 6. 查询用户角色ID
            List<Long> roleIds = userRepository.findRoleIdsByUserId(user.getId());
            log.info("查询用户角色,userId:{},roleIds:{}", user.getId(), roleIds);
            Long roleId = (roleIds != null && !roleIds.isEmpty()) ? roleIds.get(0) : null;
            user.setRoleId(roleId);

            // 7. 查询用户权限列表（通过角色查询菜单权限标识）
            List<String> permissions = List.of();
            if (roleId != null) {
                Role role = roleRepository.findById(roleId);
                log.info("查询角色信息,roleId:{},role:{}", roleId, role);
                if (role != null) {
                    List<Long> menuIds = roleRepository.findMenuIdsByRoleId(roleId);
                    log.info("查询角色菜单,roleId:{},menuIds:{}", roleId, menuIds);
                    if (menuIds != null && !menuIds.isEmpty()) {
                        // 根据菜单ID查询权限标识
                        permissions = menuIds.stream()
                                .map(menuId -> {
                                    var menu = menuRepository.findById(menuId);
                                    log.debug("查询菜单详情,menuId:{},menu:{}", menuId, menu);
                                    return menu;
                                })
                                .filter(menu -> menu != null && menu.getMenuInfo() != null && menu.getMenuInfo().getPermissionFlag() != null)
                                .map(menu -> menu.getMenuInfo().getPermissionFlag())
                                .collect(Collectors.toList());
                        log.info("最终权限列表,permissions:{}", permissions);
                    }
                }
            } else {
                log.warn("用户没有分配角色,userId:{}", user.getId());
            }

            // 8. 生成Access Token和Refresh Token
            String accessToken = tokenProvider.generateAccessToken(user);
            String refreshToken = tokenProvider.generateRefreshToken(user);

            log.info("登录成功,userId:{},account:{},roleId:{},permissions:{}", user.getId(), dto.getAccount(), roleId, permissions);

            Map<String, Object> loginResultMap = new HashMap<>();
            loginResultMap.put("accessToken", accessToken);
            loginResultMap.put("refreshToken", refreshToken);
            loginResultMap.put("expiresIn", 86400000); // 24小时(毫秒)
            loginResultMap.put("user", user);
            loginResultMap.put("permissions", permissions);

            return loginResultMap;
        } finally {
            // 清理租户上下文
            TenantContextHolder.clear();
            log.debug("清理租户上下文");
        }
    }

    /**
     * 检查登录失败次数
     *
     * @param account 账号
     */
    private void checkLoginFailCount(String account) {
        int failCount = loginAttemptRepository.getFailCount(account);

        if (failCount >= LOGIN_MAX_FAIL_COUNT) {
            log.warn("登录失败次数过多，account: {}, count: {}", account, failCount);
            throw new BusinessException(AuthErrorCodeEnum.LOGIN_ATTEMPT_EXCEEDED);
        }
    }

    /**
     * 记录登录失败
     *
     * @param account 账号
     */
    private void recordLoginFail(String account) {
        loginAttemptRepository.recordFail(account, LOGIN_LOCK_SECONDS);
    }

    /**
     * 清除登录失败计数
     *
     * @param account 账号
     */
    private void clearLoginFailCount(String account) {
        loginAttemptRepository.clearFailCount(account);
    }
}
