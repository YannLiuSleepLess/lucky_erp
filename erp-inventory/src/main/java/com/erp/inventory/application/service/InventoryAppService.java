package com.erp.inventory.application.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.common.exception.BusinessException;
import com.erp.common.result.PageResult;
import com.erp.inventory.application.assembler.InventoryConvert;
import com.erp.inventory.application.assembler.InventoryPageConvert;
import com.erp.inventory.application.dto.InventoryReqDTO;
import com.erp.inventory.application.dto.InventoryRespDTO;
import com.erp.inventory.application.dto.req.InventoryPageQueryReqDTO;
import com.erp.inventory.application.dto.resp.InventoryItemDTO;
import com.erp.inventory.domain.entity.Inventory;
import com.erp.inventory.domain.repository.InventoryRepository;
import com.erp.inventory.domain.service.MaterialWarehouseDomainService;
import com.erp.inventory.exception.InventoryErrorCodeEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 库存应用服务
 * <p>提供库存的创建、更新、删除、查询等业务操作</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryAppService {

    private final InventoryRepository inventoryRepository;
    private final MaterialWarehouseDomainService materialWarehouseDomainService;

    @Transactional(rollbackFor = Exception.class)
    public void createInventory(InventoryReqDTO reqDTO) {
        Inventory inventory = InventoryConvert.INSTANCE.inventoryReqDTOToEntityConvert(reqDTO);
        inventoryRepository.save(inventory);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateInventory(InventoryReqDTO reqDTO) {
        if (reqDTO.getId() == null) {
            throw new BusinessException(InventoryErrorCodeEnum.INVENTORY_ID_REQUIRED.getCode(), InventoryErrorCodeEnum.INVENTORY_ID_REQUIRED.getMessage());
        }
        Inventory existingInventory = inventoryRepository.findById(reqDTO.getId());
        if (existingInventory == null) {
            throw new BusinessException(InventoryErrorCodeEnum.INVENTORY_NOT_FOUND.getCode(), InventoryErrorCodeEnum.INVENTORY_NOT_FOUND.getMessage());
        }

        Inventory updatedInventory = InventoryConvert.INSTANCE.inventoryReqDTOToEntityConvert(reqDTO);
        if (updatedInventory.getInventoryInfo() != null) {
            existingInventory.updateInventoryInfo(updatedInventory.getInventoryInfo());
        }
        inventoryRepository.update(existingInventory);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteInventory(Long id) {
        Inventory inventory = inventoryRepository.findById(id);
        if (inventory == null) {
            throw new BusinessException(InventoryErrorCodeEnum.INVENTORY_NOT_FOUND.getCode(), InventoryErrorCodeEnum.INVENTORY_NOT_FOUND.getMessage());
        }
        inventoryRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public InventoryRespDTO getInventoryById(Long id) {
        Inventory inventory = inventoryRepository.findById(id);
        if (inventory == null) {
            throw new BusinessException(InventoryErrorCodeEnum.INVENTORY_NOT_FOUND.getCode(), InventoryErrorCodeEnum.INVENTORY_NOT_FOUND.getMessage());
        }
        return InventoryConvert.INSTANCE.inventoryToDTO(inventory);
    }

    @Transactional(readOnly = true)
    public List<InventoryRespDTO> getInventoryList() {
        List<Inventory> inventories = inventoryRepository.findAll();
        return inventories.stream()
                .map(InventoryConvert.INSTANCE::inventoryToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public InventoryRespDTO getInventoryByMaterialIdAndWarehouseId(Long materialId, Long warehouseId) {
        Inventory inventory = inventoryRepository.findByMaterialIdAndWarehouseId(materialId, warehouseId);
        if (inventory == null) {
            throw new BusinessException(InventoryErrorCodeEnum.INVENTORY_NOT_FOUND.getCode(), InventoryErrorCodeEnum.INVENTORY_NOT_FOUND.getMessage());
        }
        return InventoryConvert.INSTANCE.inventoryToDTO(inventory);
    }

    /**
     * 分页查询库存
     * <p>
     * 支持按物料ID、仓库ID、库存状态、批次号组合条件查询
     * 自动装配物料和仓库的基础信息
     * </p>
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 库存分页结果
     */
    @Transactional(readOnly = true)
    public PageResult<InventoryItemDTO> pageQuery(InventoryPageQueryReqDTO queryReqDTO) {
        // 1. 调用仓储层进行分页查询
        IPage<Inventory> inventoryPage = inventoryRepository.pageQuery(queryReqDTO);

        // 2. 使用MapStruct转换库存列表
        List<InventoryItemDTO> itemList = InventoryPageConvert.INSTANCE.inventoryListToItemDTOList(inventoryPage.getRecords());

        // 3. 如果没有数据，直接返回
        if (itemList == null || itemList.isEmpty()) {
            return PageResult.of(
                    inventoryPage.getTotal(),
                    inventoryPage.getPages(),
                    (int) inventoryPage.getCurrent(),
                    (int) inventoryPage.getSize(),
                    itemList
            );
        }

        // 4. 提取所有唯一的物料ID和仓库ID
        Set<Long> materialIds = itemList.stream()
                .map(InventoryItemDTO::getMaterialId)
                .filter(id -> id != null)
                .collect(Collectors.toSet());

        Set<Long> warehouseIds = itemList.stream()
                .map(InventoryItemDTO::getWarehouseId)
                .filter(id -> id != null)
                .collect(Collectors.toSet());

        // 5. 批量查询物料信息
        Map<Long, MaterialWarehouseDomainService.MaterialInfo> materialMap = Map.of();
        if (!materialIds.isEmpty()) {
            try {
                materialMap = materialWarehouseDomainService.batchQueryMaterials(List.copyOf(materialIds));
            } catch (RuntimeException e) {
                log.error("批量查询物料信息失败", e);
            }
        }

        // 6. 批量查询仓库信息
        Map<Long, MaterialWarehouseDomainService.WarehouseInfo> warehouseMap = Map.of();
        if (!warehouseIds.isEmpty()) {
            try {
                warehouseMap = materialWarehouseDomainService.batchQueryWarehouses(List.copyOf(warehouseIds));
            } catch (RuntimeException e) {
                log.error("批量查询仓库信息失败", e);
            }
        }

        // 7. 装配物料和仓库信息到DTO
        final Map<Long, MaterialWarehouseDomainService.MaterialInfo> finalMaterialMap = materialMap;
        final Map<Long, MaterialWarehouseDomainService.WarehouseInfo> finalWarehouseMap = warehouseMap;

        itemList.forEach(item -> {
            // 装配物料信息
            if (item.getMaterialId() != null && finalMaterialMap.containsKey(item.getMaterialId())) {
                MaterialWarehouseDomainService.MaterialInfo materialInfo = finalMaterialMap.get(item.getMaterialId());
                item.setMaterialName(materialInfo.getMaterialName());
                item.setMaterialCode(materialInfo.getMaterialCode());
                item.setSpec(materialInfo.getSpec());
                item.setUnit(materialInfo.getUnit());
            }

            // 装配仓库信息
            if (item.getWarehouseId() != null && finalWarehouseMap.containsKey(item.getWarehouseId())) {
                MaterialWarehouseDomainService.WarehouseInfo warehouseInfo = finalWarehouseMap.get(item.getWarehouseId());
                item.setWarehouseName(warehouseInfo.getWarehouseName());
                item.setWarehouseCode(warehouseInfo.getWarehouseCode());
            }
        });

        // 8. 返回分页结果
        return PageResult.of(
                inventoryPage.getTotal(),
                inventoryPage.getPages(),
                (int) inventoryPage.getCurrent(),
                (int) inventoryPage.getSize(),
                itemList
        );
    }
}
