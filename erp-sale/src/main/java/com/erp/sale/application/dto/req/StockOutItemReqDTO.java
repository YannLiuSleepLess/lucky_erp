package com.erp.sale.application.dto.req;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 销售出库单项请求DTO
 * <p>用于接收创建或更新销售出库项的请求数据</p>
 *
 * @author ERP Team
 */
@Data
public class StockOutItemReqDTO {
    /**
     * 出库项ID（更新时必填）
     */
    private Long id;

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
     * 批次号
     */
    private String batchNo;

    /**
     * 库位号
     */
    private String locationNo;
}
