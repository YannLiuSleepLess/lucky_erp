package com.erp.auth.infrastructure.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.erp.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 角色表
 * 对应数据库表：role
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("role")
public class RolePO extends BaseEntity {
    /**
     * 角色编码
     */
    @TableField("role_code")
    private String roleCode;
    /**
     * 角色名称
     */
    @TableField("role_name")
    private String roleName;
    /**
     * 角色描述
     */
    @TableField("role_desc")
    private String roleDesc;
    /**
     * 权限标识
     */
    @TableField("permission_flag")
    private String permissionFlag;
    /**
     * 状态（1：启用，0：禁用）
     */
    private Integer status;
}
