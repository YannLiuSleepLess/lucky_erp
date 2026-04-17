package com.erp.sale.domain.entity;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 销售订单项实体
 * <p>表示销售订单中的明细项，包含物料、数量、价格等信息</p>
 *
 * @author ERP Team
 */
@Data
public class SaleOrderItem {
    /**
     * 订单项ID
     */
    private Long id;

    /**
     * 销售订单ID
     */
    private Long saleOrderId;

    /**
     * 物料ID
     */
    private Long materialId;

    /**
     * 数量
     */
    private BigDecimal quantity;

    /**
     * 单价
     */
    private BigDecimal unitPrice;

    /**
     * 小计金额
     */
    private BigDecimal subtotal;
}
