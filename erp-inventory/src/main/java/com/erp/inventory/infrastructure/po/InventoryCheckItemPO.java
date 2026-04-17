package com.erp.inventory.infrastructure.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.erp.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 盘点单明细表
 * 对应数据库表：inventory_check_item
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("inventory_check_item")
public class InventoryCheckItemPO extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 盘点单ID
     */
    @TableField("inventory_check_id")
    private Long inventoryCheckId;

    /**
     * 物料ID
     */
    @TableField("material_id")
    private Long materialId;

    /**
     * 系统库存数量
     */
    @TableField("system_inventory_quantity")
    private BigDecimal systemInventoryQuantity;

    /**
     * 实际库存数量
     */
    @TableField("actual_inventory_quantity")
    private BigDecimal actualInventoryQuantity;

    /**
     * 差异数量
     */
    @TableField("difference_quantity")
    private BigDecimal differenceQuantity;

    /**
     * 差异原因
     */
    @TableField("difference_reason")
    private String differenceReason;

    /**
     * 批次号
     */
    @TableField("batch_no")
    private String batchNo;

    /**
     * 库位号
     */
    @TableField("location_no")
    private String locationNo;
}
