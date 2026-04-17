package com.erp.purchase.application.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class PurchaseApplyItemReqDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long purchaseApplyId;
    private Long materialId;
    private BigDecimal applyQuantity;
    private String purpose;
}
