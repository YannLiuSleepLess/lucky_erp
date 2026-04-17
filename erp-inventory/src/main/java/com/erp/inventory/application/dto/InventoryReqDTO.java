package com.erp.inventory.application.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class InventoryReqDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long tenantId;
    private Long materialId;
    private Long warehouseId;
    private BigDecimal currentQuantity;
    private BigDecimal safetyStock;
    private Integer stockStatus;
}
