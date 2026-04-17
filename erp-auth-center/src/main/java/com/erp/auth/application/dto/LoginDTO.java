package com.erp.auth.application.dto;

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
}