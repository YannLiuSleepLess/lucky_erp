package com.erp.auth.infrastructure.util;

import com.erp.auth.domain.service.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * BCrypt密码编码器实现
 * <p>使用BCrypt算法进行密码加密和验证</p>
 *
 * @author ERP Team
 */
@Component
public class BCryptPasswordEncoder implements PasswordEncoder {

    @Override
    public boolean matches(String rawPassword, String encodedPassword) {
        return PasswordEncoderUtil.matches(rawPassword, encodedPassword);
    }
}
