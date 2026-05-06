package com.erp.auth.exception;

import com.erp.common.exception.IErrorCode;
import lombok.Getter;

/**
 * 认证模块错误码枚举
 * 定义认证授权相关的错误码和错误信息
 *
 * @author ERP Team
 */
@Getter
public enum AuthErrorCodeEnum implements IErrorCode {
    // 认证相关异常
    /**
     * 登录失败，用户名或密码错误
     */
    LOGIN_FAILED(1001, "登录失败，用户名或密码错误"),
    /**
     * 令牌已过期
     */
    TOKEN_EXPIRED(1002, "令牌已过期"),
    /**
     * 令牌无效
     */
    TOKEN_INVALID(1003, "令牌无效"),
    /**
     * 权限不足
     */
    PERMISSION_DENIED(1004, "权限不足"),

    // 用户相关异常
    /**
     * 用户不存在
     */
    USER_NOT_FOUND(1101, "用户不存在"),
    /**
     * 用户已存在
     */
    USER_EXIST(1102, "用户已存在"),
    /**
     * 用户已禁用
     */
    USER_DISABLED(1103, "用户已禁用"),

    // 角色相关异常
    /**
     * 角色不存在
     */
    ROLE_NOT_FOUND(1201, "角色不存在"),
    /**
     * 角色已存在
     */
    ROLE_EXIST(1202, "角色已存在"),

    // 菜单相关异常
    /**
     * 菜单不存在
     */
    MENU_NOT_FOUND(1301, "菜单不存在"),
    /**
     * 菜单已存在
     */
    MENU_EXIST(1302, "菜单已存在"),

    // 部门相关异常
    /**
     * 部门不存在
     */
    DEPT_NOT_FOUND(1401, "部门不存在"),
    /**
     * 部门已存在
     */
    DEPT_EXIST(1402, "部门已存在"),
    /**
     * 部门下有子部门，无法删除
     */
    DEPT_HAS_CHILDREN(1403, "部门下有子部门，无法删除"),
    /**
     * 部门下有用户，无法删除
     */
    DEPT_HAS_USERS(1404, "部门下有用户，无法删除"),

    // 租户相关异常
    /**
     * 租户不存在
     */
    TENANT_NOT_FOUND(1501, "租户不存在"),
    /**
     * 租户已存在
     */
    TENANT_EXIST(1502, "租户已存在"),
    /**
     * 租户已禁用
     */
    TENANT_DISABLED(1503, "租户已禁用"),
    /**
     * 租户信息不能为空
     */
    TENANT_INFO_REQUIRED(1504, "租户信息不能为空"),
    /**
     * 租户已启用，无需重复操作
     */
    TENANT_ALREADY_ENABLED(1505, "租户已启用，无需重复操作"),
    /**
     * 租户已禁用，无需重复操作
     */
    TENANT_ALREADY_DISABLED(1506, "租户已禁用，无需重复操作"),

    // 验证码相关异常
    /**
     * 验证码错误
     */
    CAPTCHA_INVALID(1601, "验证码错误或已过期"),
    /**
     * 验证码获取过于频繁
     */
    CAPTCHA_TOO_FREQUENT(1602, "获取验证码过于频繁，请稍后再试"),
    /**
     * 登录失败次数过多
     */
    LOGIN_ATTEMPT_EXCEEDED(1603, "登录失败次数过多，请稍后再试");

    /**
     * 错误码
     */
    private final int code;

    /**
     * 错误信息
     */
    private final String message;

    /**
     * 构造函数
     *
     * @param code    错误码
     * @param message 错误信息
     */
    AuthErrorCodeEnum(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
