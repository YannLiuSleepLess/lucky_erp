package com.erp.inventory.domain.service.impl;

import com.erp.common.exception.BusinessException;
import com.erp.inventory.domain.entity.Inventory;
import com.erp.inventory.domain.repository.InventoryRepository;
import com.erp.inventory.domain.service.InventoryWarningService;
import com.erp.inventory.exception.InventoryErrorCodeEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryWarningServiceImpl implements InventoryWarningService {

    private final InventoryRepository inventoryRepository;

    @Override
    public List<Inventory> checkLowStock() {
        List<Inventory> allInventories = inventoryRepository.findAll();
        List<Inventory> lowStockInventories = new ArrayList<>();

        for (Inventory inventory : allInventories) {
            if (inventory.isStockLow()) {
                lowStockInventories.add(inventory);
                triggerWarning(inventory);
            }
        }

        return lowStockInventories;
    }

    @Override
    public boolean checkMaterialStock(Long materialId, Long warehouseId) {
        if (materialId == null || warehouseId == null) {
            throw new BusinessException(InventoryErrorCodeEnum.PARAMETER_ERROR.getCode(), InventoryErrorCodeEnum.PARAMETER_ERROR.getMessage());
        }
        Inventory inventory = inventoryRepository.findByMaterialIdAndWarehouseId(materialId, warehouseId);
        if (inventory == null) {
            return false;
        }
        if (inventory.isStockLow()) {
            triggerWarning(inventory);
            return false;
        }
        return true;
    }

    @Override
    public void triggerWarning(Inventory inventory) {
        if (inventory == null || inventory.getInventoryInfo() == null) {
            return;
        }
        log.warn("库存预警触发：物料ID={}, 仓库ID={}, 当前库存={}, 安全库存={}",
                inventory.getInventoryInfo().getMaterialId(),
                inventory.getInventoryInfo().getWarehouseId(),
                inventory.getInventoryInfo().getCurrentQuantity(),
                inventory.getInventoryInfo().getSafetyStock());
    }
}
