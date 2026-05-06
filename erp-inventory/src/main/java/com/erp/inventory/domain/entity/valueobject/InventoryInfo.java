package com.erp.inventory.domain.entity.valueobject;

import lombok.Value;

import java.io.Serializable;
import java.math.BigDecimal;

@Value
public class InventoryInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    Long materialId;
    Long warehouseId;
    BigDecimal currentQuantity;
    BigDecimal safetyStock;
    Integer inventoryStatus;
    String batchNo;
    String locationNo;
    String materialCode;
    String materialName;
    String warehouseCode;
    String warehouseName;
}
