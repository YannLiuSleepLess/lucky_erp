package com.erp.inventory.infrastructure.convert;

import com.erp.inventory.domain.entity.Inventory;
import com.erp.inventory.infrastructure.po.InventoryPO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

@Mapper
public interface InventoryPoConvert {
    InventoryPoConvert INSTANCE = Mappers.getMapper(InventoryPoConvert.class);

    @Mappings({
            @Mapping(target = "inventoryInfo", expression = "java(new com.erp.inventory.domain.entity.valueobject.InventoryInfo(inventoryPO.getMaterialId(), inventoryPO.getWarehouseId(), inventoryPO.getCurrentQuantity(), inventoryPO.getSafetyStock(), inventoryPO.getInventoryStatus(), inventoryPO.getBatchNo(), inventoryPO.getLocationNo()))")
    })
    Inventory inventoryPOToEntity(InventoryPO inventoryPO);

    @Mappings({
            @Mapping(target = "materialId", source = "inventoryInfo.materialId"),
            @Mapping(target = "warehouseId", source = "inventoryInfo.warehouseId"),
            @Mapping(target = "currentQuantity", source = "inventoryInfo.currentQuantity"),
            @Mapping(target = "safetyStock", source = "inventoryInfo.safetyStock"),
            @Mapping(target = "inventoryStatus", source = "inventoryInfo.inventoryStatus"),
            @Mapping(target = "batchNo", source = "inventoryInfo.batchNo"),
            @Mapping(target = "locationNo", source = "inventoryInfo.locationNo")
    })
    InventoryPO inventoryToPO(Inventory inventory);
}
