package com.erp.auth.application.service;

import com.erp.auth.application.dto.LoginDTO;
import com.erp.auth.domain.entity.User;
import com.erp.auth.domain.service.AuthDomainService;
import com.erp.auth.infrastructure.config.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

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

    private final AuthDomainService authDomainService;
    private final JwtTokenProvider tokenProvider;

    /**
     * 用户登录
     * 验证账号和密码，生成JWT Access Token和Refresh Token
     *
     * @param dto 登录信息，包含账号和密码
     * @return 登录结果，包含Token和用户信息；认证失败返回null
     */
    public Map<String, Object> login(LoginDTO dto) {
        log.info("用户登录请求,account:{},tenantCustomId:{}", dto.getAccount(), dto.getTenantCustomId());

        User user = authDomainService.authenticate(dto.getAccount(), dto.getPassword(), dto.getTenantCustomId());
        if (user == null) {
            log.warn("登录失败:账号或密码错误,account:{}", dto.getAccount());
            return null;
        }

        // 生成Access Token和Refresh Token
        String accessToken = tokenProvider.generateAccessToken(user);
        String refreshToken = tokenProvider.generateRefreshToken(user);

        log.info("登录成功,userId:{},account:{}", user.getId(), dto.getAccount());

        Map<String, Object> loginResultMap = new HashMap<>();
        loginResultMap.put("accessToken", accessToken);
        loginResultMap.put("refreshToken", refreshToken);
        loginResultMap.put("expiresIn", 86400000); // 24小时(毫秒)
        loginResultMap.put("user", user);

        return loginResultMap;
    }
}
