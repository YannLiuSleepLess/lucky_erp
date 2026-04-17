package com.erp.auth.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 角色数据传输对象
 * 用于在层间传输角色相关数据
 *
 * @author ERP Team
 */
@Data
public class RoleDTO {
    /**
     * 角色ID
     */
    private Long id;

    /**
     * 角色编码（必填，最大50字符）
     */
    @NotBlank(message = "角色编码不能为空")
    @Size(max = 50, message = "角色编码长度不能超过50个字符")
    private String roleCode;

    /**
     * 角色名称（必填，最大50字符）
     */
    @NotBlank(message = "角色名称不能为空")
    @Size(max = 50, message = "角色名称长度不能超过50个字符")
    private String roleName;

    /**
     * 角色编码（权限标识，最大100字符）
     */
    @Size(max = 100, message = "权限标识长度不能超过100个字符")
    private String permissionFlag;

    /**
     * 角色描述（最大200字符）
     */
    @Size(max = 200, message = "角色描述长度不能超过200个字符")
    private String roleDesc;

    /**
     * 角色状态：0-禁用，1-启用
     */
    private Integer status;

    /**
     * 已绑定的菜单ID集合
     */
    private List<Long> menuIds;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
