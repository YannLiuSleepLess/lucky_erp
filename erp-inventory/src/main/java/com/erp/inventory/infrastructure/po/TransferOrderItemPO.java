package com.erp.inventory.infrastructure.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.erp.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 调拨单明细表
 * 对应数据库表：transfer_order_item
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("transfer_order_item")
public class TransferOrderItemPO extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 调拨单ID
     */
    @TableField("transfer_order_id")
    private Long transferOrderId;

    /**
     * 物料ID
     */
    @TableField("material_id")
    private Long materialId;

    /**
     * 调拨数量
     */
    @TableField("transfer_quantity")
    private BigDecimal transferQuantity;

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
