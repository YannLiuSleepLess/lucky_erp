package com.erp.inventory.application.assembler;

import com.erp.inventory.application.dto.InventoryReqDTO;
import com.erp.inventory.application.dto.InventoryRespDTO;
import com.erp.inventory.domain.entity.Inventory;
import com.erp.inventory.domain.entity.valueobject.InventoryInfo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface InventoryConvert {
    InventoryConvert INSTANCE = Mappers.getMapper(InventoryConvert.class);

    @Mappings({
            @Mapping(target = "tenantId", source = "tenantId"),
            @Mapping(target = "inventoryInfo", expression = "java(buildInventoryInfo(inventoryReqDTO))")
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

    default InventoryInfo buildInventoryInfo(InventoryReqDTO dto) {
        if (dto == null) {
            return null;
        }
        return new InventoryInfo(
                dto.getMaterialId(),
                dto.getWarehouseId(),
                dto.getCurrentQuantity(),
                dto.getSafetyStock(),
                dto.getStockStatus(),
                null,
                null
        );
    }
}
