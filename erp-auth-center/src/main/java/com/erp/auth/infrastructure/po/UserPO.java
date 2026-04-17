package com.erp.auth.infrastructure.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.erp.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户表
 * 对应数据库表：user（注意：user是PostgreSQL保留字）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("\"user\"")
public class UserPO extends BaseEntity {
    /**
     * 姓名
     */
    @TableField("name")
    private String name;
    /**
     * 手机号
     */
    @TableField("phone")
    private String phone;
    /**
     * 邮箱
     */
    @TableField("email")
    private String email;
    /**
     * 性别
     */
    @TableField("gender")
    private Integer gender;
    /**
     * 状态
     */
    @TableField("status")
    private Integer status;
    /**
     * 部门ID
     */
    @TableField("dept_id")
    private Long deptId;
    /**
     * 账号
     */
    @TableField("account")
    private String account;
    /**
     * 密码
     */
    @TableField("password")
    private String password;
    /**
     * 登录状态
     */
    @TableField("login_status")
    private Integer loginStatus;
}
