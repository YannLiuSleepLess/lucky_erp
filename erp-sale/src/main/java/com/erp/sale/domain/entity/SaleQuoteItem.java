package com.erp.sale.domain.entity;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 销售报价项实体
 * <p>表示销售报价单中的明细项，包含物料、数量、报价等信息</p>
 *
 * @author ERP Team
 */
@Data
public class SaleQuoteItem {
    /**
     * 报价项ID
     */
    private Long id;

    /**
     * 销售报价单ID
     */
    private Long saleQuoteId;

    /**
     * 物料ID
     */
    private Long materialId;

    /**
     * 数量
     */
    private BigDecimal quantity;

    /**
     * 报价单价
     */
    private BigDecimal quoteUnitPrice;

    /**
     * 小计金额
     */
    private BigDecimal subtotal;
}
