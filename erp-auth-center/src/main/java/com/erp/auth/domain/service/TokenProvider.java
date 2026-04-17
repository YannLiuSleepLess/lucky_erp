package com.erp.auth.domain.service;

import com.erp.auth.domain.entity.User;

/**
 * Token提供者接口
 * 用于抽象Token的生成和验证逻辑，隔离技术细节
 */
public interface TokenProvider {

    /**
     * 根据用户信息生成Token
     *
     * @param user 用户实体
     * @return JWT Token字符串
     */
    String generateToken(User user);

    /**
     * 验证Token的有效性
     *
     * @param token JWT Token字符串
     * @return 是否有效
     */
    boolean validateToken(String token);
}
