package com.erp.auth.application.dto;

import lombok.Data;

/**
 * 菜单数据传输对象
 * 用于在层间传输菜单相关数据
 *
 * @author ERP Team
 */
@Data
public class MenuDTO {
    /**
     * 菜单ID
     */
    private Long id;

    /**
     * 菜单名称
     */
    private String menuName;

    /**
     * 菜单类型
     */
    private Integer menuType;

    /**
     * 权限标识
     */
    private String permissionFlag;

    /**
     * 菜单路径
     */
    private String path;

    /**
     * 菜单图标
     */
    private String icon;

    /**
     * 排序号
     */
    private Integer sort;

    /**
     * 父菜单ID
     */
    private Long parentId;
}
