package com.erp.inventory.application.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class InventoryRespDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long tenantId;
    private Long materialId;
    private Long warehouseId;
    private BigDecimal currentQuantity;
    private BigDecimal safetyStock;
    private Integer stockStatus;
    private LocalDateTime createTime;
    private Long createdBy;
}
