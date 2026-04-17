package com.erp.purchase.infrastructure.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.erp.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 采购入库单明细表
 * 对应数据库表：stock_in_item
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("stock_in_item")
public class StockInItemPO extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 入库单ID
     */
    @TableField("stock_in_id")
    private Long stockInId;

    /**
     * 物料ID
     */
    @TableField("material_id")
    private Long materialId;

    /**
     * 入库数量
     */
    @TableField("stock_in_quantity")
    private BigDecimal stockInQuantity;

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
}
