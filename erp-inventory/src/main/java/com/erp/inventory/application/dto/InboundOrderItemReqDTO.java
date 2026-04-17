package com.erp.inventory.application.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class InboundOrderItemReqDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long inboundOrderId;
    private Long materialId;
    private BigDecimal inboundQuantity;
    private BigDecimal actualUnitPrice;
    private BigDecimal subTotal;
    private String batchNo;
}
