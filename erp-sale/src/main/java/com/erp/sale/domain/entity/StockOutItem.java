package com.erp.sale.domain.entity;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 销售出库单项实体
 * <p>表示销售出库单中的明细项，包含物料、数量、价格等信息</p>
 *
 * @author ERP Team
 */
@Data
public class StockOutItem {
    /**
     * 出库项ID
     */
    private Long id;

    /**
     * 销售出库单ID
     */
    private Long stockOutId;

    /**
     * 物料ID
     */
    private Long materialId;

    /**
     * 出库数量
     */
    private BigDecimal stockOutQuantity;

    /**
     * 单价
     */
    private BigDecimal unitPrice;

    /**
     * 小计金额
     */
    private BigDecimal subtotal;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 库位号
     */
    private String locationNo;
}
