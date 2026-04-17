package com.erp.auth.domain.entity;

import com.erp.auth.domain.entity.valueobject.RoleInfo;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 角色实体
 * 代表系统中的用户角色，用于权限控制
 *
 * @author ERP Team
 */
@Data
public class Role {
    /**
     * 角色ID
     */
    private Long id;

    /**
     * 角色信息，包含角色名称、编码等
     */
    private RoleInfo roleInfo;

    /**
     * 所属租户ID
     */
    private Long tenantId;

    /**
     * 角色状态：0-禁用，1-启用
     */
    private Integer status;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
