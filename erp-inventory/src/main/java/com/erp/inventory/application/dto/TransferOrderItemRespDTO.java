package com.erp.inventory.application.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class TransferOrderItemRespDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long transferOrderId;
    private Long materialId;
    private BigDecimal transferQuantity;
}
