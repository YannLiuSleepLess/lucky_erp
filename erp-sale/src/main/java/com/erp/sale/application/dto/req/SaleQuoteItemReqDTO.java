package com.erp.sale.application.dto.req;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 销售报价项请求DTO
 * <p>用于接收创建或更新销售报价项的请求数据</p>
 *
 * @author ERP Team
 */
@Data
public class SaleQuoteItemReqDTO {
    /**
     * 报价项ID（更新时必填）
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
}
