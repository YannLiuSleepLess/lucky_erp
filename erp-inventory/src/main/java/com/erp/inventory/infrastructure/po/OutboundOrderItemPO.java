package com.erp.inventory.infrastructure.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.erp.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 出库单明细表
 * 对应数据库表：outbound_order_item
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("outbound_order_item")
public class OutboundOrderItemPO extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 出库单ID
     */
    @TableField("outbound_order_id")
    private Long outboundOrderId;

    /**
     * 物料ID
     */
    @TableField("material_id")
    private Long materialId;

    /**
     * 出库数量
     */
    @TableField("outbound_quantity")
    private BigDecimal outboundQuantity;

    /**
     * 单价
     */
    @TableField("unit_price")
    private BigDecimal unitPrice;

    /**
     * 小计
     */
    @TableField("subtotal")
    private BigDecimal subtotal;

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
