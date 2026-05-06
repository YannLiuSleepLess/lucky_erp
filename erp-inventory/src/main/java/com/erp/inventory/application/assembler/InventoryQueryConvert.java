package com.erp.inventory.application.assembler;

import com.erp.inventory.domain.dto.resp.InventoryQueryRespDTO;
import com.erp.inventory.domain.entity.Inventory;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 库存查询响应转换器
 *
 * @author ERP Team
 */
@Mapper
public interface InventoryQueryConvert {
    InventoryQueryConvert INSTANCE = Mappers.getMapper(InventoryQueryConvert.class);

    /**
     * 将Inventory实体列表转换为查询响应DTO列表
     */
    List<InventoryQueryRespDTO> inventoryListToQueryRespDTOList(List<Inventory> inventories);

    /**
     * 将单个Inventory实体转换为查询响应DTO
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
    InventoryQueryRespDTO inventoryToQueryRespDTO(Inventory inventory);
}
