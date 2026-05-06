package com.erp.auth.domain.service;

/**
 * 密码编码器接口
 * <p>抽象密码加密和验证逻辑，隔离技术实现细节</p>
 *
 * @author ERP Team
 */
public interface PasswordEncoder {

    /**
     * 验证密码是否匹配
     *
     * @param rawPassword     明文密码
     * @param encodedPassword 加密后的密码
     * @return 是否匹配
     */
    boolean matches(String rawPassword, String encodedPassword);
}
