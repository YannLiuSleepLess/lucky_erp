package com.erp.inventory.domain.service.impl;

import com.erp.common.exception.BusinessException;
import com.erp.common.exception.ErrorCodeEnum;
import com.erp.inventory.domain.dto.MaterialInfoDTO;
import com.erp.inventory.domain.dto.WarehouseInfoDTO;
import com.erp.inventory.domain.entity.*;
import com.erp.inventory.domain.entity.valueobject.*;
import com.erp.inventory.domain.repository.InventoryRepository;
import com.erp.inventory.domain.service.InventoryChangeService;
import com.erp.inventory.exception.InventoryErrorCodeEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryChangeServiceImpl implements InventoryChangeService {

    private final InventoryRepository inventoryRepository;

    @Override
    public void handleInbound(InboundOrder inboundOrder,
                              Map<Long, MaterialInfoDTO> materialMap,
                              Map<Long, WarehouseInfoDTO> warehouseMap) {
        if (inboundOrder == null || inboundOrder.getInboundInfo() == null) {
            throw new BusinessException(ErrorCodeEnum.VALIDATION_ERROR);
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
                // 从传入的映射中获取冗余字段数据
                MaterialInfoDTO materialInfo = materialMap != null ? materialMap.get(materialId) : null;
                WarehouseInfoDTO warehouseInfo = warehouseMap != null ? warehouseMap.get(warehouseId) : null;

                String materialCode = materialInfo != null ? materialInfo.getMaterialCode() : null;
                String materialName = materialInfo != null ? materialInfo.getMaterialName() : null;
                String warehouseCode = warehouseInfo != null ? warehouseInfo.getWarehouseCode() : null;
                String warehouseName = warehouseInfo != null ? warehouseInfo.getWarehouseName() : null;

                inventory = createNewInventory(materialId, warehouseId, tenantId, quantity, new BigDecimal("20"), batchNo, null,
                        materialCode, materialName, warehouseCode, warehouseName);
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
            throw new BusinessException(ErrorCodeEnum.VALIDATION_ERROR);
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
                throw new BusinessException(InventoryErrorCodeEnum.INVENTORY_NOT_FOUND);
            }
            inventory.decreaseStock(quantity);
            inventoryRepository.update(inventory);
        }
    }

    @Override
    public void handleTransfer(TransferOrder transferOrder,
                               Map<Long, MaterialInfoDTO> materialMap,
                               Map<Long, WarehouseInfoDTO> sourceWarehouseMap,
                               Map<Long, WarehouseInfoDTO> targetWarehouseMap) {
        log.info("开始处理调拨单库存变更，调拨单ID: {}, 源仓库ID: {}, 目标仓库ID: {}",
                transferOrder.getId(),
                transferOrder.getTransferInfo().getSourceWarehouseId(),
                transferOrder.getTransferInfo().getTargetWarehouseId());

        if (transferOrder == null || transferOrder.getTransferInfo() == null) {
            throw new BusinessException(ErrorCodeEnum.VALIDATION_ERROR);
        }
        if (!transferOrder.isValidTransfer()) {
            throw new BusinessException(ErrorCodeEnum.VALIDATION_ERROR);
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

            log.info("处理调拨明细：物料ID: {}, 调拨数量: {}", materialId, quantity);

            Inventory sourceInventory = inventoryRepository.findByMaterialIdAndWarehouseId(materialId, sourceWarehouseId);
            if (sourceInventory == null) {
                log.error("源仓库库存不存在，物料ID: {}, 源仓库ID: {}", materialId, sourceWarehouseId);
                throw new BusinessException(InventoryErrorCodeEnum.INVENTORY_NOT_FOUND);
            }

            log.info("源仓库当前库存：物料ID: {}, 仓库ID: {}, 当前数量: {}",
                    materialId, sourceWarehouseId, sourceInventory.getInventoryInfo().getCurrentQuantity());

            sourceInventory.decreaseStock(quantity);
            log.info("源仓库扣减后库存：物料ID: {}, 仓库ID: {}, 新数量: {}",
                    materialId, sourceWarehouseId, sourceInventory.getInventoryInfo().getCurrentQuantity());
            inventoryRepository.update(sourceInventory);
            log.info("源仓库库存更新成功");

            Inventory targetInventory = inventoryRepository.findByMaterialIdAndWarehouseId(materialId, targetWarehouseId);
            if (targetInventory == null) {
                log.info("目标仓库库存不存在，创建新库存记录，物料ID: {}, 目标仓库ID: {}", materialId, targetWarehouseId);
                // 调拨场景也生成批次号
                String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
                String orderSuffix = String.format("%06d", transferOrder.getId() % 1000000);
                String batchNo = "BATCH" + dateStr + orderSuffix;

                // 从传入的映射中获取冗余字段数据
                MaterialInfoDTO materialInfo = materialMap != null ? materialMap.get(materialId) : null;
                WarehouseInfoDTO targetWarehouseInfo = targetWarehouseMap != null ? targetWarehouseMap.get(targetWarehouseId) : null;

                String materialCode = materialInfo != null ? materialInfo.getMaterialCode() : null;
                String materialName = materialInfo != null ? materialInfo.getMaterialName() : null;
                String warehouseCode = targetWarehouseInfo != null ? targetWarehouseInfo.getWarehouseCode() : null;
                String warehouseName = targetWarehouseInfo != null ? targetWarehouseInfo.getWarehouseName() : null;

                targetInventory = createNewInventory(materialId, targetWarehouseId, tenantId, quantity, new BigDecimal("20"), batchNo, null,
                        materialCode, materialName, warehouseCode, warehouseName);
                inventoryRepository.save(targetInventory);
                log.info("目标仓库新库存创建成功，数量: {}", quantity);
            } else {
                log.info("目标仓库当前库存：物料ID: {}, 仓库ID: {}, 当前数量: {}",
                        materialId, targetWarehouseId, targetInventory.getInventoryInfo().getCurrentQuantity());
                targetInventory.increaseStock(quantity);
                log.info("目标仓库增加后库存：物料ID: {}, 仓库ID: {}, 新数量: {}",
                        materialId, targetWarehouseId, targetInventory.getInventoryInfo().getCurrentQuantity());
                inventoryRepository.update(targetInventory);
                log.info("目标仓库库存更新成功");
            }
        }

        log.info("调拨单库存变更处理完成");
    }

    private Inventory createNewInventory(Long materialId, Long warehouseId, Long tenantId, BigDecimal quantity, BigDecimal safetyStock,
                                         String batchNo, String locationNo, String materialCode, String materialName,
                                         String warehouseCode, String warehouseName) {
        // 计算库存状态：根据当前库存和安全库存的关系
        Integer stockStatus = calculateStockStatus(quantity, safetyStock);
        InventoryInfo inventoryInfo = new InventoryInfo(materialId, warehouseId, quantity, safetyStock, stockStatus,
                batchNo, locationNo, materialCode, materialName, warehouseCode, warehouseName);
        return new Inventory(null, tenantId, inventoryInfo);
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
            return com.erp.inventory.constant.InventoryStockStatusConstant.STOCK_STATUS_LOW;
        } else if (currentQuantity.compareTo(safetyStock.multiply(new BigDecimal("2"))) > 0) {
            return com.erp.inventory.constant.InventoryStockStatusConstant.STOCK_STATUS_HIGH;
        }
        return com.erp.inventory.constant.InventoryStockStatusConstant.STOCK_STATUS_NORMAL;
    }
}
