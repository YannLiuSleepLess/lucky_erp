package com.erp.auth.domain.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户数据传输对象
 * 用于在层间传输用户相关数据
 *
 * @author ERP Team
 */
@Data
public class UserDTO {
    /**
     * 用户ID
     */
    private Long id;

    /**
     * 账号（必填，最大50字符，仅允许字母、数字、下划线）
     */
    @NotBlank(message = "账号不能为空")
    @Size(max = 50, message = "账号长度不能超过50个字符")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "账号只能包含字母、数字和下划线")
    private String account;

    /**
     * 密码（必填，最大100字符）
     */
    @NotBlank(message = "密码不能为空")
    @Size(max = 100, message = "密码长度不能超过100个字符")
    private String password;

    /**
     * 姓名（必填，最大50字符）
     */
    @NotBlank(message = "姓名不能为空")
    @Size(max = 50, message = "姓名长度不能超过50个字符")
    private String name;

    /**
     * 电话号码（可选，最大20字符）
     */
    @Size(max = 20, message = "手机号长度不能超过20个字符")
    private String phone;

    /**
     * 邮箱地址（可选，最大100字符）
     */
    @Email(message = "邮箱格式不正确")
    @Size(max = 100, message = "邮箱长度不能超过100个字符")
    private String email;

    /**
     * 性别：0-女，1-男
     */
    private Integer gender;

    /**
     * 登录状态
     */
    private Integer loginStatus;

    /**
     * 所属部门ID
     */
    private Long deptId;

    /**
     * 所属部门名称
     */
    private String deptName;

    /**
     * 所属租户ID（由系统自动设置，前端无需传递）
     */
    private Long tenantId;

    /**
     * 用户状态：0-禁用，1-启用
     */
    private Integer status;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 所属角色ID（单角色模型）
     */
    private Long roleId;
}
