package com.erp.purchase.application.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class PurchaseOrderItemReqDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long purchaseOrderId;
    private Long materialId;
    private BigDecimal quantity;
    private BigDecimal unitPrice;
    private BigDecimal subtotal;
}
