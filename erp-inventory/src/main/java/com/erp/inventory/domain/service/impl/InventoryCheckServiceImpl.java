package com.erp.inventory.domain.service.impl;

import com.erp.common.exception.BusinessException;
import com.erp.common.exception.ErrorCodeEnum;
import com.erp.inventory.constant.InventoryStockStatusConstant;
import com.erp.inventory.domain.dto.MaterialInfoDTO;
import com.erp.inventory.domain.dto.WarehouseInfoDTO;
import com.erp.inventory.domain.entity.Inventory;
import com.erp.inventory.domain.entity.InventoryCheck;
import com.erp.inventory.domain.entity.InventoryCheckItem;
import com.erp.inventory.domain.entity.valueobject.CheckItemInfo;
import com.erp.inventory.domain.entity.valueobject.InventoryInfo;
import com.erp.inventory.domain.repository.InventoryRepository;
import com.erp.inventory.domain.service.InventoryCheckService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class InventoryCheckServiceImpl implements InventoryCheckService {

    private final InventoryRepository inventoryRepository;

    @Override
    public void executeCheck(InventoryCheck inventoryCheck) {
        if (inventoryCheck == null || inventoryCheck.getCheckInfo() == null) {
            throw new BusinessException(ErrorCodeEnum.VALIDATION_ERROR);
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
    public void handleDiff(InventoryCheck inventoryCheck,
                           Map<Long, MaterialInfoDTO> materialMap,
                           Map<Long, WarehouseInfoDTO> warehouseMap) {
        if (inventoryCheck == null || inventoryCheck.getCheckInfo() == null) {
            throw new BusinessException(ErrorCodeEnum.VALIDATION_ERROR);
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
                    // 计算库存状态：根据当前库存和安全库存的关系
                    Integer stockStatus = calculateStockStatus(diffQuantity, new BigDecimal("20"));

                    // 从传入的映射中获取冗余字段数据
                    MaterialInfoDTO materialInfo = materialMap != null ? materialMap.get(materialId) : null;
                    WarehouseInfoDTO warehouseInfo = warehouseMap != null ? warehouseMap.get(warehouseId) : null;

                    String materialCode = materialInfo != null ? materialInfo.getMaterialCode() : null;
                    String materialName = materialInfo != null ? materialInfo.getMaterialName() : null;
                    String warehouseCode = warehouseInfo != null ? warehouseInfo.getWarehouseCode() : null;
                    String warehouseName = warehouseInfo != null ? warehouseInfo.getWarehouseName() : null;

                    InventoryInfo inventoryInfo = new InventoryInfo(
                            materialId,
                            warehouseId,
                            diffQuantity,
                            new BigDecimal("20"),
                            stockStatus,
                            null,
                            null,
                            materialCode,
                            materialName,
                            warehouseCode,
                            warehouseName
                    );
                    inventory = new Inventory(null, tenantId, inventoryInfo);
                    inventoryRepository.save(inventory);
                }
            } else {
                if (diffQuantity.compareTo(BigDecimal.ZERO) > 0) {
                    inventory.increaseStock(diffQuantity);
                } else {
                    inventory.decreaseStock(diffQuantity.abs());
                }
                inventoryRepository.update(inventory);
            }
        }
    }

    /**
     * 计算库存状态
     *
     * @param currentQuantity 当前库存数量
     * @param safetyStock     安全库存
     * @return 库存状态：1-正常，2-低于安全库存，3-高于预警库存
     */
    private Integer calculateStockStatus(BigDecimal currentQuantity, BigDecimal safetyStock) {
        if (currentQuantity.compareTo(safetyStock) < 0) {
            return InventoryStockStatusConstant.STOCK_STATUS_LOW;
        } else if (currentQuantity.compareTo(safetyStock.multiply(new BigDecimal("2"))) > 0) {
            return InventoryStockStatusConstant.STOCK_STATUS_HIGH;
        }
        return InventoryStockStatusConstant.STOCK_STATUS_NORMAL;
    }
}
