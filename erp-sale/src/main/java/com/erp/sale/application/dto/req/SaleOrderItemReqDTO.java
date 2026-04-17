package com.erp.sale.application.dto.req;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 销售订单项请求DTO
 * <p>用于接收创建或更新销售订单项的请求数据</p>
 *
 * @author ERP Team
 */
@Data
public class SaleOrderItemReqDTO {
    /**
     * 订单项ID（更新时必填）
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
     * 单价
     */
    private BigDecimal unitPrice;
}
