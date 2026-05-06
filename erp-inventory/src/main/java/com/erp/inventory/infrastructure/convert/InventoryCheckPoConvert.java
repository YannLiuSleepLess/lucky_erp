package com.erp.inventory.infrastructure.convert;

import com.erp.inventory.domain.entity.InventoryCheck;
import com.erp.inventory.domain.entity.InventoryCheckItem;
import com.erp.inventory.infrastructure.po.InventoryCheckItemPO;
import com.erp.inventory.infrastructure.po.InventoryCheckPO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface InventoryCheckPoConvert {
    InventoryCheckPoConvert INSTANCE = Mappers.getMapper(InventoryCheckPoConvert.class);

    @Mappings({
            @Mapping(target = "items", ignore = true),
            @Mapping(target = "checkInfo.checkNo", source = "checkNo"),
            @Mapping(target = "checkInfo.checkDate", source = "checkDate"),
            @Mapping(target = "checkInfo.warehouseId", source = "warehouseId"),
            @Mapping(target = "checkInfo.warehouseName", source = "warehouseName"),
            @Mapping(target = "checkInfo.status", source = "status"),
            @Mapping(target = "checkInfo.remark", source = "remark")
    })
    InventoryCheck inventoryCheckPOToEntity(InventoryCheckPO inventoryCheckPO);

    @Mappings({
            @Mapping(target = "items", source = "items")
    })
    default InventoryCheck inventoryCheckPOToEntity(InventoryCheckPO inventoryCheckPO, List<InventoryCheckItemPO> inventoryCheckItemPOs) {
        InventoryCheck inventoryCheck = inventoryCheckPOToEntity(inventoryCheckPO);
        if (inventoryCheckItemPOs != null && !inventoryCheckItemPOs.isEmpty()) {
            inventoryCheck.setItems(inventoryCheckItemPOsToEntities(inventoryCheckItemPOs));
        }
        return inventoryCheck;
    }

    @Mappings({
            @Mapping(target = "checkNo", source = "checkInfo.checkNo"),
            @Mapping(target = "checkDate", source = "checkInfo.checkDate"),
            @Mapping(target = "warehouseId", source = "checkInfo.warehouseId"),
            @Mapping(target = "warehouseName", source = "checkInfo.warehouseName"),
            @Mapping(target = "status", source = "checkInfo.status"),
            @Mapping(target = "remark", source = "checkInfo.remark")
    })
    InventoryCheckPO inventoryCheckToPO(InventoryCheck inventoryCheck);

    @Mappings({
            @Mapping(target = "inventoryCheckId", source = "inventoryCheck.id")
    })
    List<InventoryCheckItemPO> inventoryCheckItemsToPOs(List<InventoryCheckItem> items);

    default List<InventoryCheckItemPO> inventoryCheckItemsToPOs(InventoryCheck inventoryCheck) {
        if (inventoryCheck == null || inventoryCheck.getItems() == null) {
            return null;
        }
        return inventoryCheckItemsToPOs(inventoryCheck.getItems());
    }

    @Mappings({
            @Mapping(target = "checkItemInfo.materialId", source = "materialId"),
            @Mapping(target = "checkItemInfo.systemInventoryQuantity", source = "systemInventoryQuantity"),
            @Mapping(target = "checkItemInfo.actualInventoryQuantity", source = "actualInventoryQuantity"),
            @Mapping(target = "checkItemInfo.differenceQuantity", source = "differenceQuantity"),
            @Mapping(target = "checkItemInfo.differenceReason", source = "differenceReason"),
            @Mapping(target = "checkItemInfo.batchNo", source = "batchNo"),
            @Mapping(target = "checkItemInfo.locationNo", source = "locationNo")
    })
    InventoryCheckItem inventoryCheckItemPOToEntity(InventoryCheckItemPO inventoryCheckItemPO);

    List<InventoryCheckItem> inventoryCheckItemPOsToEntities(List<InventoryCheckItemPO> inventoryCheckItemPOs);

    @Mappings({
            @Mapping(target = "materialId", source = "checkItemInfo.materialId"),
            @Mapping(target = "systemInventoryQuantity", source = "checkItemInfo.systemInventoryQuantity"),
            @Mapping(target = "actualInventoryQuantity", source = "checkItemInfo.actualInventoryQuantity"),
            @Mapping(target = "differenceQuantity", source = "checkItemInfo.differenceQuantity"),
            @Mapping(target = "differenceReason", source = "checkItemInfo.differenceReason"),
            @Mapping(target = "batchNo", source = "checkItemInfo.batchNo"),
            @Mapping(target = "locationNo", source = "checkItemInfo.locationNo")
    })
    InventoryCheckItemPO inventoryCheckItemToPO(InventoryCheckItem inventoryCheckItem);
}
