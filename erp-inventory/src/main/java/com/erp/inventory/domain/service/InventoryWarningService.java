package com.erp.inventory.domain.service;

import com.erp.inventory.domain.entity.Inventory;

import java.util.List;

public interface InventoryWarningService {

    List<Inventory> checkLowStock();

    boolean checkMaterialStock(Long materialId, Long warehouseId);

    void triggerWarning(Inventory inventory);
}
