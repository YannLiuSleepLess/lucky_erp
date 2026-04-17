package com.erp.inventory.domain.service.impl;

import com.erp.common.exception.BusinessException;
import com.erp.inventory.domain.entity.*;
import com.erp.inventory.domain.entity.valueobject.*;
import com.erp.inventory.domain.repository.InventoryRepository;
import com.erp.inventory.domain.service.InventoryChangeService;
import com.erp.inventory.exception.InventoryErrorCodeEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class InventoryChangeServiceImpl implements InventoryChangeService {

    private final InventoryRepository inventoryRepository;

    @Override
    public void handleInbound(InboundOrder inboundOrder) {
        if (inboundOrder == null || inboundOrder.getInboundInfo() == null) {
            throw new BusinessException(InventoryErrorCodeEnum.PARAMETER_ERROR.getCode(), InventoryErrorCodeEnum.PARAMETER_ERROR.getMessage());
        }
        Long warehouseId = inboundOrder.getInboundInfo().getWarehouseId();
        Long tenantId = inboundOrder.getTenantId();

        for (InboundOrderItem item : inboundOrder.getItems()) {
            InboundItemInfo itemInfo = item.getInboundItemInfo();
            if (itemInfo == null) {
                continue;
            }
            Long materialId = itemInfo.getMaterialId();
            BigDecimal quantity = itemInfo.getInboundQuantity();

            // 使用入库单明细中已有的批次号
            String batchNo = itemInfo.getBatchNo();
            if (batchNo == null || batchNo.isEmpty()) {
                // 如果入库单中没有批次号，则生成（兼容旧数据）
                String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
                String orderSuffix = String.format("%06d", inboundOrder.getId() % 1000000);
                batchNo = "BATCH" + dateStr + orderSuffix;
            }

            Inventory inventory = inventoryRepository.findByMaterialIdAndWarehouseId(materialId, warehouseId);
            if (inventory == null) {
                inventory = createNewInventory(materialId, warehouseId, tenantId, quantity, new BigDecimal("20"), batchNo, null);
                inventoryRepository.save(inventory);
            } else {
                inventory.increaseStock(quantity);
                inventoryRepository.update(inventory);
            }
        }
    }

    @Override
    public void handleOutbound(OutboundOrder outboundOrder) {
        if (outboundOrder == null || outboundOrder.getOutboundInfo() == null) {
            throw new BusinessException(InventoryErrorCodeEnum.PARAMETER_ERROR.getCode(), InventoryErrorCodeEnum.PARAMETER_ERROR.getMessage());
        }
        Long warehouseId = outboundOrder.getOutboundInfo().getWarehouseId();

        for (OutboundOrderItem item : outboundOrder.getItems()) {
            OutboundItemInfo itemInfo = item.getOutboundItemInfo();
            if (itemInfo == null) {
                continue;
            }
            Long materialId = itemInfo.getMaterialId();
            BigDecimal quantity = itemInfo.getOutboundQuantity();

            Inventory inventory = inventoryRepository.findByMaterialIdAndWarehouseId(materialId, warehouseId);
            if (inventory == null) {
                throw new BusinessException(InventoryErrorCodeEnum.INVENTORY_NOT_FOUND.getCode(), InventoryErrorCodeEnum.INVENTORY_NOT_FOUND.getMessage());
            }
            try {
                inventory.decreaseStock(quantity);
            } catch (IllegalArgumentException e) {
                throw new BusinessException(InventoryErrorCodeEnum.INVENTORY_INSUFFICIENT.getCode(), InventoryErrorCodeEnum.INVENTORY_INSUFFICIENT.getMessage());
            }
            inventoryRepository.update(inventory);
        }
    }

    @Override
    public void handleTransfer(TransferOrder transferOrder) {
        if (transferOrder == null || transferOrder.getTransferInfo() == null) {
            throw new BusinessException(InventoryErrorCodeEnum.PARAMETER_ERROR.getCode(), InventoryErrorCodeEnum.PARAMETER_ERROR.getMessage());
        }
        if (!transferOrder.isValidTransfer()) {
            throw new BusinessException(InventoryErrorCodeEnum.PARAMETER_ERROR.getCode(), InventoryErrorCodeEnum.PARAMETER_ERROR.getMessage());
        }
        TransferInfo transferInfo = transferOrder.getTransferInfo();
        Long sourceWarehouseId = transferInfo.getSourceWarehouseId();
        Long targetWarehouseId = transferInfo.getTargetWarehouseId();
        Long tenantId = transferOrder.getTenantId();

        for (TransferOrderItem item : transferOrder.getItems()) {
            TransferItemInfo itemInfo = item.getTransferItemInfo();
            if (itemInfo == null) {
                continue;
            }
            Long materialId = itemInfo.getMaterialId();
            BigDecimal quantity = itemInfo.getTransferQuantity();

            Inventory sourceInventory = inventoryRepository.findByMaterialIdAndWarehouseId(materialId, sourceWarehouseId);
            if (sourceInventory == null) {
                throw new BusinessException(InventoryErrorCodeEnum.INVENTORY_NOT_FOUND.getCode(), InventoryErrorCodeEnum.INVENTORY_NOT_FOUND.getMessage());
            }
            try {
                sourceInventory.decreaseStock(quantity);
            } catch (IllegalArgumentException e) {
                throw new BusinessException(InventoryErrorCodeEnum.INVENTORY_INSUFFICIENT.getCode(), InventoryErrorCodeEnum.INVENTORY_INSUFFICIENT.getMessage());
            }
            inventoryRepository.update(sourceInventory);

            Inventory targetInventory = inventoryRepository.findByMaterialIdAndWarehouseId(materialId, targetWarehouseId);
            if (targetInventory == null) {
                // 调拨场景也生成批次号
                String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
                String orderSuffix = String.format("%06d", transferOrder.getId() % 1000000);
                String batchNo = "BATCH" + dateStr + orderSuffix;
                targetInventory = createNewInventory(materialId, targetWarehouseId, tenantId, quantity, new BigDecimal("20"), batchNo, null);
                inventoryRepository.save(targetInventory);
            } else {
                targetInventory.increaseStock(quantity);
                inventoryRepository.update(targetInventory);
            }
        }
    }

    private Inventory createNewInventory(Long materialId, Long warehouseId, Long tenantId, BigDecimal quantity, BigDecimal safetyStock, String batchNo, String locationNo) {
        InventoryInfo inventoryInfo = new InventoryInfo(materialId, warehouseId, quantity, safetyStock, 1, batchNo, locationNo);
        return new Inventory(null, tenantId, inventoryInfo);
    }
}
