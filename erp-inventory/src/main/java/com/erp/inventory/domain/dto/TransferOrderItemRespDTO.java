package com.erp.inventory.domain.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class TransferOrderItemRespDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long transferOrderId;
    private Long materialId;
    private String materialCode;
    private String materialName;
    private String spec;
    private String unit;
    private BigDecimal transferQuantity;
}
