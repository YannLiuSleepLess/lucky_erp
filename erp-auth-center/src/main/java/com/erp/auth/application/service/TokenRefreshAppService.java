package com.erp.auth.application.service;

import com.erp.auth.domain.entity.User;
import com.erp.auth.domain.repository.UserRepository;
import com.erp.auth.infrastructure.config.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * Token刷新应用服务
 * 负责Access Token和Refresh Token的刷新流程
 *
 * @author ERP Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TokenRefreshAppService {

    private final JwtTokenProvider tokenProvider;
    private final UserRepository userRepository;

    /**
     * 刷新Token
     * 使用Refresh Token获取新的Access Token和Refresh Token
     *
     * @param refreshToken 当前的Refresh Token
     * @return 包含新Token的Map,失败返回null
     */
    public Map<String, Object> refreshToken(String refreshToken) {
        log.info("开始刷新Token");

        // 1. 验证Refresh Token有效性
        if (!tokenProvider.validateToken(refreshToken)) {
            log.warn("Refresh Token无效或已过期");
            return null;
        }

        // 2. 解析Token获取用户信息
        Map<String, Object> claims = tokenProvider.parseToken(refreshToken);
        if (claims == null) {
            log.warn("无法解析Refresh Token");
            return null;
        }

        // 3. 验证Token类型
        String tokenType = (String) claims.get("type");
        if (!"refresh".equals(tokenType)) {
            log.warn("Token类型错误,期望refresh,实际:{}", tokenType);
            return null;
        }

        // 4. 获取用户ID并查询用户
        Long userId = ((Number) claims.get("id")).longValue();
        User user = userRepository.findById(userId);
        if (user == null) {
            log.warn("用户不存在,userId:{}", userId);
            return null;
        }

        // 5. 生成新的Access Token和Refresh Token
        String newAccessToken = tokenProvider.generateAccessToken(user);
        String newRefreshToken = tokenProvider.generateRefreshToken(user);

        log.info("Token刷新成功,userId:{}", userId);

        // 6. 返回新Token
        Map<String, Object> result = new HashMap<>();
        result.put("accessToken", newAccessToken);
        result.put("refreshToken", newRefreshToken);
        result.put("expiresIn", 86400000); // 24小时(毫秒)

        return result;
    }
}
