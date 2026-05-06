package com.erp.inventory.infrastructure.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.erp.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 库存表
 * 对应数据库表：inventory
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("inventory")
public class InventoryPO extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 物料ID
     */
    @TableField("material_id")
    private Long materialId;

    /**
     * 仓库ID
     */
    @TableField("warehouse_id")
    private Long warehouseId;

    /**
     * 当前库存数量
     */
    @TableField("current_quantity")
    private BigDecimal currentQuantity;

    /**
     * 安全库存
     */
    @TableField("safety_stock")
    private BigDecimal safetyStock;

    /**
     * 库存状态
     */
    @TableField("inventory_status")
    private Integer inventoryStatus;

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

    /**
     * 物料编码（冗余字段）
     */
    @TableField("material_code")
    private String materialCode;

    /**
     * 物料名称（冗余字段）
     */
    @TableField("material_name")
    private String materialName;

    /**
     * 仓库编码（冗余字段）
     */
    @TableField("warehouse_code")
    private String warehouseCode;

    /**
     * 仓库名称（冗余字段）
     */
    @TableField("warehouse_name")
    private String warehouseName;
}
