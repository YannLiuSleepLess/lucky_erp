package com.erp.inventory.application.assembler;

import com.erp.inventory.domain.dto.resp.InventoryItemDTO;
import com.erp.inventory.domain.entity.Inventory;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 库存分页响应转换器
 * 用于将Inventory领域实体转换为分页响应ItemDTO
 *
 * @author ERP Team
 */
@Mapper
public interface InventoryPageConvert {
    InventoryPageConvert INSTANCE = Mappers.getMapper(InventoryPageConvert.class);

    /**
     * 将Inventory实体列表转换为分页响应项DTO列表
     *
     * @param inventories 库存实体列表
     * @return 库存分页响应项DTO列表
     */
    List<InventoryItemDTO> inventoryListToItemDTOList(List<Inventory> inventories);

    /**
     * 将单个Inventory实体转换为分页响应项DTO
     *
     * @param inventory 库存实体
     * @return 库存分页响应项DTO
     */
    @Mapping(target = "materialId", source = "inventoryInfo.materialId")
    @Mapping(target = "materialCode", source = "inventoryInfo.materialCode")
    @Mapping(target = "materialName", source = "inventoryInfo.materialName")
    @Mapping(target = "warehouseId", source = "inventoryInfo.warehouseId")
    @Mapping(target = "warehouseCode", source = "inventoryInfo.warehouseCode")
    @Mapping(target = "warehouseName", source = "inventoryInfo.warehouseName")
    @Mapping(target = "currentQuantity", source = "inventoryInfo.currentQuantity")
    @Mapping(target = "safetyStock", source = "inventoryInfo.safetyStock")
    @Mapping(target = "stockStatus", source = "inventoryInfo.inventoryStatus")
    @Mapping(target = "batchNo", source = "inventoryInfo.batchNo")
    @Mapping(target = "locationNo", source = "inventoryInfo.locationNo")
    InventoryItemDTO inventoryToItemDTO(Inventory inventory);
}
