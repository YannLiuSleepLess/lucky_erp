package com.erp.auth.domain.entity;

import com.erp.auth.domain.entity.valueobject.MenuInfo;
import lombok.Data;

/**
 * 菜单实体
 * 代表系统中的菜单项，用于权限控制和导航
 *
 * @author ERP Team
 */
@Data
public class Menu {
    /**
     * 菜单ID
     */
    private Long id;

    /**
     * 菜单信息，包含菜单名称、路径、图标等
     */
    private MenuInfo menuInfo;

    /**
     * 所属租户ID
     */
    private Long tenantId;
}
