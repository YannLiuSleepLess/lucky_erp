package com.erp.auth.infrastructure.config;

import com.erp.auth.domain.entity.User;
import com.erp.auth.domain.service.TokenProvider;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * JWT Token提供者实现
 * 将JWT技术细节封装在基础设施层,支持云原生网关认证架构
 *
 * @author ERP Team
 */
@Slf4j
@Component
public class JwtTokenProvider implements TokenProvider {

    /**
     * JWT签名密钥(从环境变量或配置文件读取)
     */
    @Value("${jwt.secret:erp_auth_secret_key_2026_production}")
    private String secretKey;

    /**
     * Access Token有效期(默认24小时)
     */
    @Value("${jwt.access-token-expiration:86400000}")
    private long accessTokenExpiration;

    /**
     * Refresh Token有效期(默认7天)
     */
    @Value("${jwt.refresh-token-expiration:604800000}")
    private long refreshTokenExpiration;

    /**
     * 生成Access Token
     * 包含用户基本信息和角色列表,供APISIX网关验证和后端服务使用
     *
     * @param user 用户实体
     * @return JWT Access Token字符串
     */
    @Override
    public String generateToken(User user) {
        return generateAccessToken(user);
    }

    /**
     * 生成Access Token(短期有效,用于API访问)
     *
     * @param user  用户实体
     * @param roles 用户角色列表(可选)
     * @return JWT Access Token
     */
    public String generateAccessToken(User user, List<String> roles) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", user.getId());
        claims.put("account", user.getLoginInfo().getAccount());
        claims.put("name", user.getUserInfo().getName());
        claims.put("tenantId", user.getTenantId());

        // 添加角色信息(如果提供)
        if (roles != null && !roles.isEmpty()) {
            claims.put("roles", roles);
        }

        // Token类型标识
        claims.put("type", "access");

        return Jwts.builder()
                .setClaims(claims)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + accessTokenExpiration))
                .signWith(SignatureAlgorithm.HS256, secretKey)
                .compact();
    }

    /**
     * 生成Access Token(不包含角色信息)
     *
     * @param user 用户实体
     * @return JWT Access Token
     */
    public String generateAccessToken(User user) {
        return generateAccessToken(user, null);
    }

    /**
     * 生成Refresh Token(长期有效,用于刷新Access Token)
     *
     * @param user 用户实体
     * @return JWT Refresh Token
     */
    public String generateRefreshToken(User user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", user.getId());
        claims.put("account", user.getLoginInfo().getAccount());
        claims.put("tenantId", user.getTenantId());
        claims.put("type", "refresh");

        return Jwts.builder()
                .setClaims(claims)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + refreshTokenExpiration))
                .signWith(SignatureAlgorithm.HS256, secretKey)
                .compact();
    }

    /**
     * 验证Token的有效性
     *
     * @param token JWT Token字符串
     * @return 是否有效
     */
    @Override
    public boolean validateToken(String token) {
        try {
            Jwts.parser().setSigningKey(secretKey).parseClaimsJws(token);
            return true;
        } catch (JwtException e) {
            log.debug("JWT token validation failed: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 解析Token获取Claims
     *
     * @param token JWT Token字符串
     * @return Claims对象
     */
    public Map<String, Object> parseToken(String token) {
        try {
            return Jwts.parser()
                    .setSigningKey(secretKey)
                    .parseClaimsJws(token)
                    .getBody();
        } catch (JwtException e) {
            log.debug("Failed to parse JWT token: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 检查Token是否过期
     *
     * @param token JWT Token字符串
     * @return 是否已过期
     */
    public boolean isTokenExpired(String token) {
        try {
            var claims = Jwts.parser()
                    .setSigningKey(secretKey)
                    .parseClaimsJws(token)
                    .getBody();
            return claims.getExpiration().before(new Date());
        } catch (JwtException e) {
            log.debug("Failed to check token expiration, treating as expired: {}", e.getMessage());
            return true;
        }
    }
}
