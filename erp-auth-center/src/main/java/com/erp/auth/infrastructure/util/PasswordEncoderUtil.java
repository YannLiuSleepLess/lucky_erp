package com.erp.auth.infrastructure.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 密码加密工具类
 * 使用BCrypt算法对密码进行加密和验证
 *
 * @author ERP Team
 */
@Component
public class PasswordEncoderUtil {

    private static final PasswordEncoder PASSWORD_ENCODER = new BCryptPasswordEncoder();

    /**
     * 对明文密码进行加密
     *
     * @param rawPassword 明文密码
     * @return BCrypt加密后的密码
     */
    public static String encode(String rawPassword) {
        return PASSWORD_ENCODER.encode(rawPassword);
    }

    /**
     * 验证明文密码是否与加密后的密码匹配
     *
     * @param rawPassword     明文密码
     * @param encodedPassword 加密后的密码
     * @return 是否匹配
     */
    public static boolean matches(String rawPassword, String encodedPassword) {
        return PASSWORD_ENCODER.matches(rawPassword, encodedPassword);
    }

    /**
     * 生成BCrypt加密密码(用于SQL脚本)
     * 这是一个静态方法,方便在生成初始化脚本时调用
     *
     * @param rawPassword 明文密码
     * @return BCrypt加密后的密码
     */
    public static String generateBCryptHash(String rawPassword) {
        return PASSWORD_ENCODER.encode(rawPassword);
    }
}
