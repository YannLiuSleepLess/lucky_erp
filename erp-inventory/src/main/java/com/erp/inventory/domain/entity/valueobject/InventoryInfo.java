package com.erp.inventory.domain.entity.valueobject;

import lombok.Getter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

@Getter
public final class InventoryInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Long materialId;
    private final Long warehouseId;
    private final BigDecimal currentQuantity;
    private final BigDecimal safetyStock;
    private final Integer inventoryStatus;
    private final String batchNo;
    private final String locationNo;

    public InventoryInfo(Long materialId, Long warehouseId, BigDecimal currentQuantity, BigDecimal safetyStock, Integer inventoryStatus, String batchNo, String locationNo) {
        this.materialId = materialId;
        this.warehouseId = warehouseId;
        this.currentQuantity = currentQuantity;
        this.safetyStock = safetyStock;
        this.inventoryStatus = inventoryStatus;
        this.batchNo = batchNo;
        this.locationNo = locationNo;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        InventoryInfo that = (InventoryInfo) o;
        return Objects.equals(materialId, that.materialId) &&
                Objects.equals(warehouseId, that.warehouseId) &&
                Objects.equals(currentQuantity, that.currentQuantity) &&
                Objects.equals(safetyStock, that.safetyStock) &&
                Objects.equals(inventoryStatus, that.inventoryStatus) &&
                Objects.equals(batchNo, that.batchNo) &&
                Objects.equals(locationNo, that.locationNo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(materialId, warehouseId, currentQuantity, safetyStock, inventoryStatus, batchNo, locationNo);
    }
}
