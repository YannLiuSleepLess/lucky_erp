package com.erp.auth.domain.dto;

import lombok.Data;

/**
 * 登录数据传输对象
 * 用于用户登录时传输认证信息
 *
 * @author ERP Team
 */
@Data
public class LoginDTO {
    /**
     * 账号
     */
    private String account;

    /**
     * 密码
     */
    private String password;

    /**
     * 租户自定义ID（如：TENANT001）
     */
    private String tenantCustomId;

    /**
     * 验证码ID
     */
    private String captchaId;

    /**
     * 验证码
     */
    private String captchaCode;
}