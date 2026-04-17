package com.erp.inventory.domain.service.impl;

import com.erp.common.exception.BusinessException;
import com.erp.inventory.constant.InventoryStockStatusConstant;
import com.erp.inventory.domain.entity.Inventory;
import com.erp.inventory.domain.entity.InventoryCheck;
import com.erp.inventory.domain.entity.InventoryCheckItem;
import com.erp.inventory.domain.entity.valueobject.CheckItemInfo;
import com.erp.inventory.domain.entity.valueobject.InventoryInfo;
import com.erp.inventory.domain.repository.InventoryRepository;
import com.erp.inventory.domain.service.InventoryCheckService;
import com.erp.inventory.exception.InventoryErrorCodeEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class InventoryCheckServiceImpl implements InventoryCheckService {

    private final InventoryRepository inventoryRepository;

    @Override
    public void executeCheck(InventoryCheck inventoryCheck) {
        if (inventoryCheck == null || inventoryCheck.getCheckInfo() == null) {
            throw new BusinessException(InventoryErrorCodeEnum.PARAMETER_ERROR.getCode(), InventoryErrorCodeEnum.PARAMETER_ERROR.getMessage());
        }
        Long warehouseId = inventoryCheck.getCheckInfo().getWarehouseId();

        for (int i = 0; i < inventoryCheck.getItems().size(); i++) {
            InventoryCheckItem item = inventoryCheck.getItems().get(i);
            CheckItemInfo itemInfo = item.getCheckItemInfo();
            if (itemInfo == null) {
                continue;
            }
            Long materialId = itemInfo.getMaterialId();
            BigDecimal actualQuantity = itemInfo.getActualInventoryQuantity();

            Inventory inventory = inventoryRepository.findByMaterialIdAndWarehouseId(materialId, warehouseId);
            BigDecimal systemQuantity = BigDecimal.ZERO;
            if (inventory != null && inventory.getInventoryInfo() != null) {
                systemQuantity = inventory.getInventoryInfo().getCurrentQuantity();
            }
            BigDecimal diffQuantity = actualQuantity.subtract(systemQuantity);

            CheckItemInfo newItemInfo = new CheckItemInfo(
                    materialId,
                    systemQuantity,
                    actualQuantity,
                    diffQuantity,
                    itemInfo.getDifferenceReason(),
                    null,
                    null
            );
            item.updateItemInfo(newItemInfo);
        }
    }

    @Override
    public void handleDiff(InventoryCheck inventoryCheck) {
        if (inventoryCheck == null || inventoryCheck.getCheckInfo() == null) {
            throw new BusinessException(InventoryErrorCodeEnum.PARAMETER_ERROR.getCode(), InventoryErrorCodeEnum.PARAMETER_ERROR.getMessage());
        }
        Long warehouseId = inventoryCheck.getCheckInfo().getWarehouseId();
        Long tenantId = inventoryCheck.getTenantId();

        for (InventoryCheckItem item : inventoryCheck.getItems()) {
            CheckItemInfo itemInfo = item.getCheckItemInfo();
            if (itemInfo == null) {
                continue;
            }
            if (!item.hasDiff()) {
                continue;
            }

            Long materialId = itemInfo.getMaterialId();
            BigDecimal diffQuantity = itemInfo.getDifferenceQuantity();

            Inventory inventory = inventoryRepository.findByMaterialIdAndWarehouseId(materialId, warehouseId);
            if (inventory == null) {
                if (diffQuantity.compareTo(BigDecimal.ZERO) > 0) {
                    InventoryInfo inventoryInfo = new InventoryInfo(
                            materialId,
                            warehouseId,
                            diffQuantity,
                            new BigDecimal("20"),
                            InventoryStockStatusConstant.STOCK_STATUS_NORMAL,
                            null,
                            null
                    );
                    inventory = new Inventory(null, tenantId, inventoryInfo);
                    inventoryRepository.save(inventory);
                }
            } else {
                if (diffQuantity.compareTo(BigDecimal.ZERO) > 0) {
                    inventory.increaseStock(diffQuantity);
                } else {
                    try {
                        inventory.decreaseStock(diffQuantity.abs());
                    } catch (IllegalArgumentException e) {
                        throw new BusinessException(InventoryErrorCodeEnum.INVENTORY_INSUFFICIENT.getCode(), InventoryErrorCodeEnum.INVENTORY_INSUFFICIENT.getMessage());
                    }
                }
                inventoryRepository.update(inventory);
            }
        }
    }
}
