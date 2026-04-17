package com.erp.inventory.domain.service;

import com.erp.inventory.domain.entity.InventoryCheck;

public interface InventoryCheckService {

    void executeCheck(InventoryCheck inventoryCheck);

    void handleDiff(InventoryCheck inventoryCheck);
}
