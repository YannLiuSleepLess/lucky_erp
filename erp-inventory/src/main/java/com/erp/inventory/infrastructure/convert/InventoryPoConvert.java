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
            @Mapping(target = "inventoryInfo.materialId", source = "materialId"),
            @Mapping(target = "inventoryInfo.warehouseId", source = "warehouseId"),
            @Mapping(target = "inventoryInfo.currentQuantity", source = "currentQuantity"),
            @Mapping(target = "inventoryInfo.safetyStock", source = "safetyStock"),
            @Mapping(target = "inventoryInfo.inventoryStatus", source = "inventoryStatus"),
            @Mapping(target = "inventoryInfo.batchNo", source = "batchNo"),
            @Mapping(target = "inventoryInfo.locationNo", source = "locationNo"),
            @Mapping(target = "inventoryInfo.materialCode", source = "materialCode"),
            @Mapping(target = "inventoryInfo.materialName", source = "materialName"),
            @Mapping(target = "inventoryInfo.warehouseCode", source = "warehouseCode"),
            @Mapping(target = "inventoryInfo.warehouseName", source = "warehouseName")
    })
    Inventory inventoryPOToEntity(InventoryPO inventoryPO);

    @Mappings({
            @Mapping(target = "materialId", source = "inventoryInfo.materialId"),
            @Mapping(target = "warehouseId", source = "inventoryInfo.warehouseId"),
            @Mapping(target = "currentQuantity", source = "inventoryInfo.currentQuantity"),
            @Mapping(target = "safetyStock", source = "inventoryInfo.safetyStock"),
            @Mapping(target = "inventoryStatus", source = "inventoryInfo.inventoryStatus"),
            @Mapping(target = "batchNo", source = "inventoryInfo.batchNo"),
            @Mapping(target = "locationNo", source = "inventoryInfo.locationNo"),
            @Mapping(target = "materialCode", source = "inventoryInfo.materialCode"),
            @Mapping(target = "materialName", source = "inventoryInfo.materialName"),
            @Mapping(target = "warehouseCode", source = "inventoryInfo.warehouseCode"),
            @Mapping(target = "warehouseName", source = "inventoryInfo.warehouseName")
    })
    InventoryPO inventoryToPO(Inventory inventory);
}
