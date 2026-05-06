package com.erp.inventory.domain.entity;

import com.erp.common.exception.BusinessException;
import com.erp.inventory.constant.InventoryStockStatusConstant;
import com.erp.inventory.domain.entity.valueobject.InventoryInfo;
import com.erp.inventory.exception.InventoryErrorCodeEnum;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;

@Getter
@Setter
public class Inventory implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long tenantId;
    private InventoryInfo inventoryInfo;

    public Inventory() {
    }

    public Inventory(Long id, Long tenantId, InventoryInfo inventoryInfo) {
        this.id = id;
        this.tenantId = tenantId;
        this.inventoryInfo = inventoryInfo;
    }

    public void increaseStock(BigDecimal quantity) {
        if (inventoryInfo != null) {
            BigDecimal newQuantity = inventoryInfo.getCurrentQuantity().add(quantity);
            Integer newStatus = calculateStockStatus(newQuantity, inventoryInfo.getSafetyStock());
            this.inventoryInfo = new InventoryInfo(
                    inventoryInfo.getMaterialId(),
                    inventoryInfo.getWarehouseId(),
                    newQuantity,
                    inventoryInfo.getSafetyStock(),
                    newStatus,
                    inventoryInfo.getBatchNo(),
                    inventoryInfo.getLocationNo(),
                    inventoryInfo.getMaterialCode(),
                    inventoryInfo.getMaterialName(),
                    inventoryInfo.getWarehouseCode(),
                    inventoryInfo.getWarehouseName()
            );
        }
    }

    public void decreaseStock(BigDecimal quantity) {
        if (inventoryInfo != null) {
            BigDecimal newQuantity = inventoryInfo.getCurrentQuantity().subtract(quantity);
            if (newQuantity.compareTo(BigDecimal.ZERO) < 0) {
                throw new BusinessException(InventoryErrorCodeEnum.INVENTORY_INSUFFICIENT);
            }
            Integer newStatus = calculateStockStatus(newQuantity, inventoryInfo.getSafetyStock());
            this.inventoryInfo = new InventoryInfo(
                    inventoryInfo.getMaterialId(),
                    inventoryInfo.getWarehouseId(),
                    newQuantity,
                    inventoryInfo.getSafetyStock(),
                    newStatus,
                    inventoryInfo.getBatchNo(),
                    inventoryInfo.getLocationNo(),
                    inventoryInfo.getMaterialCode(),
                    inventoryInfo.getMaterialName(),
                    inventoryInfo.getWarehouseCode(),
                    inventoryInfo.getWarehouseName()
            );
        }
    }

    public void updateSafetyStock(BigDecimal safetyStock) {
        if (inventoryInfo != null) {
            Integer newStatus = calculateStockStatus(inventoryInfo.getCurrentQuantity(), safetyStock);
            this.inventoryInfo = new InventoryInfo(
                    inventoryInfo.getMaterialId(),
                    inventoryInfo.getWarehouseId(),
                    inventoryInfo.getCurrentQuantity(),
                    safetyStock,
                    newStatus,
                    inventoryInfo.getBatchNo(),
                    inventoryInfo.getLocationNo(),
                    inventoryInfo.getMaterialCode(),
                    inventoryInfo.getMaterialName(),
                    inventoryInfo.getWarehouseCode(),
                    inventoryInfo.getWarehouseName()
            );
        }
    }

    public boolean isStockLow() {
        if (inventoryInfo == null) {
            return false;
        }
        return inventoryInfo.getInventoryStatus() == InventoryStockStatusConstant.STOCK_STATUS_LOW;
    }

    private Integer calculateStockStatus(BigDecimal currentQuantity, BigDecimal safetyStock) {
        if (currentQuantity.compareTo(safetyStock) < 0) {
            return InventoryStockStatusConstant.STOCK_STATUS_LOW;
        } else if (currentQuantity.compareTo(safetyStock.multiply(new BigDecimal("2"))) > 0) {
            return InventoryStockStatusConstant.STOCK_STATUS_HIGH;
        }
        return InventoryStockStatusConstant.STOCK_STATUS_NORMAL;
    }

    public void updateInventoryInfo(InventoryInfo newInfo) {
        this.inventoryInfo = newInfo;
    }
}
