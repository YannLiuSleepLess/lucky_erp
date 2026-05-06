package com.erp.inventory.infrastructure.convert;

import com.erp.inventory.domain.entity.TransferOrder;
import com.erp.inventory.domain.entity.TransferOrderItem;
import com.erp.inventory.infrastructure.po.TransferOrderItemPO;
import com.erp.inventory.infrastructure.po.TransferOrderPO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface TransferOrderPoConvert {
    TransferOrderPoConvert INSTANCE = Mappers.getMapper(TransferOrderPoConvert.class);

    @Mappings({
            @Mapping(target = "items", ignore = true),
            @Mapping(target = "transferInfo.transferNo", source = "transferNo"),
            @Mapping(target = "transferInfo.transferDate", source = "transferDate"),
            @Mapping(target = "transferInfo.sourceWarehouseId", source = "sourceWarehouseId"),
            @Mapping(target = "transferInfo.targetWarehouseId", source = "targetWarehouseId"),
            @Mapping(target = "transferInfo.sourceWarehouseName", source = "sourceWarehouseName"),
            @Mapping(target = "transferInfo.targetWarehouseName", source = "targetWarehouseName"),
            @Mapping(target = "transferInfo.status", source = "status"),
            @Mapping(target = "transferInfo.remark", source = "remark")
    })
    TransferOrder transferOrderPOToEntity(TransferOrderPO transferOrderPO);

    @Mappings({
            @Mapping(target = "items", source = "items")
    })
    default TransferOrder transferOrderPOToEntity(TransferOrderPO transferOrderPO, List<TransferOrderItemPO> transferOrderItemPOs) {
        TransferOrder transferOrder = transferOrderPOToEntity(transferOrderPO);
        if (transferOrderItemPOs != null && !transferOrderItemPOs.isEmpty()) {
            transferOrder.setItems(transferOrderItemPOsToEntities(transferOrderItemPOs));
        }
        return transferOrder;
    }

    @Mappings({
            @Mapping(target = "transferNo", source = "transferInfo.transferNo"),
            @Mapping(target = "transferDate", source = "transferInfo.transferDate"),
            @Mapping(target = "sourceWarehouseId", source = "transferInfo.sourceWarehouseId"),
            @Mapping(target = "targetWarehouseId", source = "transferInfo.targetWarehouseId"),
            @Mapping(target = "sourceWarehouseName", source = "transferInfo.sourceWarehouseName"),
            @Mapping(target = "targetWarehouseName", source = "transferInfo.targetWarehouseName"),
            @Mapping(target = "status", source = "transferInfo.status"),
            @Mapping(target = "remark", source = "transferInfo.remark")
    })
    TransferOrderPO transferOrderToPO(TransferOrder transferOrder);

    @Mappings({
            @Mapping(target = "transferOrderId", source = "transferOrder.id")
    })
    List<TransferOrderItemPO> transferOrderItemsToPOs(List<TransferOrderItem> items);

    default List<TransferOrderItemPO> transferOrderItemsToPOs(TransferOrder transferOrder) {
        if (transferOrder == null || transferOrder.getItems() == null) {
            return null;
        }
        return transferOrderItemsToPOs(transferOrder.getItems());
    }

    @Mappings({
            @Mapping(target = "transferItemInfo.materialId", source = "materialId"),
            @Mapping(target = "transferItemInfo.transferQuantity", source = "transferQuantity"),
            @Mapping(target = "transferItemInfo.batchNo", source = "batchNo"),
            @Mapping(target = "transferItemInfo.locationNo", source = "locationNo")
    })
    TransferOrderItem transferOrderItemPOToEntity(TransferOrderItemPO transferOrderItemPO);

    List<TransferOrderItem> transferOrderItemPOsToEntities(List<TransferOrderItemPO> transferOrderItemPOs);

    @Mappings({
            @Mapping(target = "materialId", source = "transferItemInfo.materialId"),
            @Mapping(target = "transferQuantity", source = "transferItemInfo.transferQuantity")
    })
    TransferOrderItemPO transferOrderItemToPO(TransferOrderItem transferOrderItem);
}
