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
            @Mapping(target = "checkInfo", expression = "java(new CheckInfo(inventoryCheckPO.getCheckNo(), inventoryCheckPO.getCheckDate(), inventoryCheckPO.getWarehouseId(), inventoryCheckPO.getStatus(), inventoryCheckPO.getRemark()))")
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
            @Mapping(target = "checkItemInfo", expression = "java(new CheckItemInfo(inventoryCheckItemPO.getMaterialId(), inventoryCheckItemPO.getSystemInventoryQuantity(), inventoryCheckItemPO.getActualInventoryQuantity(), inventoryCheckItemPO.getDifferenceQuantity(), inventoryCheckItemPO.getDifferenceReason(), inventoryCheckItemPO.getBatchNo(), inventoryCheckItemPO.getLocationNo()))")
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
