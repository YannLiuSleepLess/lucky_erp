package com.erp.inventory.application.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.common.exception.BusinessException;
import com.erp.common.result.PageResult;
import com.erp.inventory.application.assembler.InventoryConvert;
import com.erp.inventory.application.assembler.InventoryPageConvert;
import com.erp.inventory.application.assembler.InventoryQueryConvert;
import com.erp.inventory.domain.dto.InventoryReqDTO;
import com.erp.inventory.domain.dto.InventoryRespDTO;
import com.erp.inventory.domain.dto.MaterialInfoDTO;
import com.erp.inventory.domain.dto.req.InventoryPageQueryReqDTO;
import com.erp.inventory.domain.dto.req.InventoryQueryReqDTO;
import com.erp.inventory.domain.dto.resp.InventoryItemDTO;
import com.erp.inventory.domain.dto.resp.InventoryQueryRespDTO;
import com.erp.inventory.domain.entity.Inventory;
import com.erp.inventory.domain.repository.BasicDataRepository;
import com.erp.inventory.domain.repository.InventoryRepository;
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
    private final BasicDataRepository basicDataRepository;

    @Transactional(rollbackFor = Exception.class)
    public void createInventory(InventoryReqDTO reqDTO) {
        Inventory inventory = InventoryConvert.INSTANCE.inventoryReqDTOToEntityConvert(reqDTO);
        inventoryRepository.save(inventory);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateInventory(InventoryReqDTO reqDTO) {
        if (reqDTO.getId() == null) {
            throw new BusinessException(InventoryErrorCodeEnum.INVENTORY_ID_REQUIRED);
        }
        Inventory existingInventory = inventoryRepository.findById(reqDTO.getId());
        if (existingInventory == null) {
            throw new BusinessException(InventoryErrorCodeEnum.INVENTORY_NOT_FOUND);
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
            throw new BusinessException(InventoryErrorCodeEnum.INVENTORY_NOT_FOUND);
        }
        inventoryRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public InventoryRespDTO getInventoryById(Long id) {
        Inventory inventory = inventoryRepository.findById(id);
        if (inventory == null) {
            throw new BusinessException(InventoryErrorCodeEnum.INVENTORY_NOT_FOUND);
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
            throw new BusinessException(InventoryErrorCodeEnum.INVENTORY_NOT_FOUND);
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

        // 4. 提取所有唯一的物料ID
        Set<Long> materialIds = itemList.stream()
                .map(InventoryItemDTO::getMaterialId)
                .filter(id -> id != null)
                .collect(Collectors.toSet());

        // 5. 批量查询物料信息（补充spec、unit等字段）
        Map<Long, MaterialInfoDTO> materialMap = Map.of();
        if (!materialIds.isEmpty()) {
            try {
                materialMap = basicDataRepository.batchQueryMaterials(List.copyOf(materialIds));
            } catch (RuntimeException e) {
                log.error("批量查询物料信息失败", e);
            }
        }

        // 6. 装配物料其他信息到DTO（仓库信息已从冗余字段获取，无需Feign）
        final Map<Long, MaterialInfoDTO> finalMaterialMap = materialMap;
        itemList.forEach(item -> {
            // 装配物料信息
            if (item.getMaterialId() != null && finalMaterialMap.containsKey(item.getMaterialId())) {
                MaterialInfoDTO materialInfo = finalMaterialMap.get(item.getMaterialId());
                // 补充冗余字段中没有的字段
                item.setSpec(materialInfo.getSpec());
                item.setUnit(materialInfo.getUnit());
            }
            // 注意：warehouseCode和warehouseName已经从库存表的冗余字段映射，无需额外处理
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

    /**
     * 根据仓库ID和物料关键字查询库存列表
     * <p>
     * 支持通过物料编码或名称模糊查询指定仓库的库存
     * 使用冗余字段直接查询，再Feign补充物料其他信息
     * </p>
     *
     * @param queryReqDTO 查询请求参数
     * @return 库存列表
     */
    @Transactional(readOnly = true)
    public List<InventoryQueryRespDTO> queryByWarehouseAndMaterial(InventoryQueryReqDTO queryReqDTO) {
        // 1. 调用仓储层查询库存列表（使用冗余字段）
        List<Inventory> inventories = inventoryRepository.findByWarehouseIdAndMaterialKeyword(
                queryReqDTO.getWarehouseId(),
                queryReqDTO.getMaterialKeyword()
        );

        // 2. 如果没有数据，直接返回
        if (inventories == null || inventories.isEmpty()) {
            return List.of();
        }

        // 3. 使用MapStruct转换为DTO
        List<InventoryQueryRespDTO> respDTOList = InventoryQueryConvert.INSTANCE.inventoryListToQueryRespDTOList(inventories);

        // 4. 提取所有唯一的物料ID
        Set<Long> materialIds = respDTOList.stream()
                .map(InventoryQueryRespDTO::getMaterialId)
                .filter(id -> id != null)
                .collect(Collectors.toSet());

        // 5. 批量查询物料信息（补充spec、unit等字段）
        Map<Long, MaterialInfoDTO> materialMap = Map.of();
        if (!materialIds.isEmpty()) {
            try {
                materialMap = basicDataRepository.batchQueryMaterials(List.copyOf(materialIds));
            } catch (RuntimeException e) {
                log.error("批量查询物料信息失败", e);
            }
        }

        // 6. 装配物料其他信息到DTO（冗余字段已从数据库映射，只需补充spec、unit）
        final Map<Long, MaterialInfoDTO> finalMaterialMap = materialMap;
        respDTOList.forEach(dto -> {
            if (dto.getMaterialId() != null && finalMaterialMap.containsKey(dto.getMaterialId())) {
                MaterialInfoDTO materialInfo = finalMaterialMap.get(dto.getMaterialId());
                dto.setSpec(materialInfo.getSpec());
                dto.setUnit(materialInfo.getUnit());
            }
        });

        return respDTOList;
    }
}
