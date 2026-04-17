package com.erp.sale.application.dto.resp;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 销售报价项响应DTO
 * <p>用于返回销售报价项的查询结果数据</p>
 *
 * @author ERP Team
 */
@Data
public class SaleQuoteItemRespDTO {
    /**
     * 报价项ID
     */
    private Long id;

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
