package com.erp.inventory.infrastructure.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.erp.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 盘点单表
 * 对应数据库表：inventory_check
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("inventory_check")
public class InventoryCheckPO extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 盘点编号
     */
    @TableField("check_no")
    private String checkNo;

    /**
     * 盘点日期
     */
    @TableField("check_date")
    private LocalDateTime checkDate;

    /**
     * 仓库ID
     */
    @TableField("warehouse_id")
    private Long warehouseId;

    /**
     * 仓库名称（冗余字段）
     */
    @TableField("warehouse_name")
    private String warehouseName;

    /**
     * 状态（1：待确认，2：已完成）
     */
    @TableField("status")
    private Integer status;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;
}
