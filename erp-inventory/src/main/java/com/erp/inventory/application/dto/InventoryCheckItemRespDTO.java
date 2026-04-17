package com.erp.inventory.application.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class InventoryCheckItemRespDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long inventoryCheckId;
    private Long materialId;
    private BigDecimal systemQuantity;
    private BigDecimal actualQuantity;
    private BigDecimal diffQuantity;
    private String diffReason;
}
