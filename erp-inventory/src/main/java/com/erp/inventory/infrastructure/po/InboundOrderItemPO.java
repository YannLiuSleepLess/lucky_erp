package com.erp.inventory.infrastructure.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.erp.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 入库单明细表
 * 对应数据库表：inbound_order_item
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("inbound_order_item")
public class InboundOrderItemPO extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 入库单ID
     */
    @TableField("inbound_order_id")
    private Long inboundOrderId;

    /**
     * 物料ID
     */
    @TableField("material_id")
    private Long materialId;

    /**
     * 入库数量
     */
    @TableField("inbound_quantity")
    private BigDecimal inboundQuantity;

    /**
     * 实际单价
     */
    @TableField("actual_unit_price")
    private BigDecimal actualUnitPrice;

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
