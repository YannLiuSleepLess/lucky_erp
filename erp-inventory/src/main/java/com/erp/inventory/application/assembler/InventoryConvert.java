package com.erp.inventory.application.assembler;

import com.erp.inventory.domain.dto.InventoryReqDTO;
import com.erp.inventory.domain.dto.InventoryRespDTO;
import com.erp.inventory.domain.entity.Inventory;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface InventoryConvert {
    InventoryConvert INSTANCE = Mappers.getMapper(InventoryConvert.class);

    @Mappings({
            @Mapping(target = "tenantId", source = "tenantId"),
            @Mapping(source = "materialId", target = "inventoryInfo.materialId"),
            @Mapping(source = "warehouseId", target = "inventoryInfo.warehouseId"),
            @Mapping(source = "currentQuantity", target = "inventoryInfo.currentQuantity"),
            @Mapping(source = "safetyStock", target = "inventoryInfo.safetyStock"),
            @Mapping(source = "stockStatus", target = "inventoryInfo.inventoryStatus"),
            @Mapping(target = "inventoryInfo.batchNo", ignore = true),
            @Mapping(target = "inventoryInfo.locationNo", ignore = true)
    })
    Inventory inventoryReqDTOToEntityConvert(InventoryReqDTO inventoryReqDTO);

    @Mappings({
            @Mapping(target = "tenantId", source = "tenantId"),
            @Mapping(target = "materialId", source = "inventoryInfo.materialId"),
            @Mapping(target = "warehouseId", source = "inventoryInfo.warehouseId"),
            @Mapping(target = "currentQuantity", source = "inventoryInfo.currentQuantity"),
            @Mapping(target = "safetyStock", source = "inventoryInfo.safetyStock"),
            @Mapping(target = "stockStatus", source = "inventoryInfo.inventoryStatus")
    })
    InventoryRespDTO inventoryToDTO(Inventory inventory);
}
