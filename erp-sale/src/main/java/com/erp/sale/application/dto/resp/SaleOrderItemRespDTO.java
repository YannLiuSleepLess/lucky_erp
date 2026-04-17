package com.erp.sale.application.dto.resp;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 销售订单项响应DTO
 * <p>用于返回销售订单项的查询结果数据</p>
 *
 * @author ERP Team
 */
@Data
public class SaleOrderItemRespDTO {
    /**
     * 订单项ID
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

    /**
     * 小计金额
     */
    private BigDecimal subtotal;
}
