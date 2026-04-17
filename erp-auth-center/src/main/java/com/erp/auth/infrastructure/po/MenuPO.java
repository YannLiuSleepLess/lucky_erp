package com.erp.auth.infrastructure.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.erp.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 菜单表
 * 对应数据库表：menu
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("menu")
public class MenuPO extends BaseEntity {
    /**
     * 菜单名称
     */
    @TableField("menu_name")
    private String menuName;
    /**
     * 菜单类型
     */
    @TableField("menu_type")
    private Integer menuType;
    /**
     * 权限标识
     */
    @TableField("permission_flag")
    private String permissionFlag;
    /**
     * 路径
     */
    @TableField("path")
    private String path;
    /**
     * 图标
     */
    @TableField("icon")
    private String icon;
    /**
     * 排序
     */
    @TableField("sort")
    private Integer sort;
    /**
     * 父菜单ID
     */
    @TableField("parent_id")
    private Long parentId;
}
