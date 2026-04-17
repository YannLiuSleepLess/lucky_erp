package com.erp.purchase.application.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 采购入库单明细请求DTO
 * <p>用于接收创建或更新采购入库单明细的请求数据</p>
 *
 * @author ERP Team
 */
@Data
public class StockInItemReqDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long stockInId;
    private Long materialId;
    private BigDecimal stockInQuantity;
    private BigDecimal unitPrice;
    private BigDecimal subtotal;
    private String batchNo;
}
