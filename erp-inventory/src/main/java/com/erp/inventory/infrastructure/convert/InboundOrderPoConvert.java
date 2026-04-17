package com.erp.inventory.infrastructure.convert;

import com.erp.inventory.domain.entity.InboundOrder;
import com.erp.inventory.domain.entity.InboundOrderItem;
import com.erp.inventory.infrastructure.po.InboundOrderItemPO;
import com.erp.inventory.infrastructure.po.InboundOrderPO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface InboundOrderPoConvert {
    InboundOrderPoConvert INSTANCE = Mappers.getMapper(InboundOrderPoConvert.class);

    @Mappings({
            @Mapping(target = "items", ignore = true),
            @Mapping(target = "inboundInfo", expression = "java(new InboundInfo(inboundOrderPO.getInboundNo(), inboundOrderPO.getInboundDate(), inboundOrderPO.getPurchaseOrderId(), inboundOrderPO.getPurchaseOrderNo(), inboundOrderPO.getWarehouseId(), inboundOrderPO.getWarehouseName(), inboundOrderPO.getTotalAmount(), inboundOrderPO.getStatus(), inboundOrderPO.getRemark()))")
    })
    InboundOrder inboundOrderPOToEntity(InboundOrderPO inboundOrderPO);

    @Mappings({
            @Mapping(target = "items", source = "items")
    })
    default InboundOrder inboundOrderPOToEntity(InboundOrderPO inboundOrderPO, List<InboundOrderItemPO> inboundOrderItemPOs) {
        InboundOrder inboundOrder = inboundOrderPOToEntity(inboundOrderPO);
        if (inboundOrderItemPOs != null && !inboundOrderItemPOs.isEmpty()) {
            inboundOrder.setItems(inboundOrderItemPOsToEntities(inboundOrderItemPOs));
        }
        return inboundOrder;
    }

    @Mappings({
            @Mapping(target = "inboundNo", source = "inboundInfo.inboundNo"),
            @Mapping(target = "inboundDate", source = "inboundInfo.inboundDate"),
            @Mapping(target = "purchaseOrderId", source = "inboundInfo.purchaseOrderId"),
            @Mapping(target = "purchaseOrderNo", source = "inboundInfo.purchaseOrderNo"),
            @Mapping(target = "warehouseId", source = "inboundInfo.warehouseId"),
            @Mapping(target = "warehouseName", source = "inboundInfo.warehouseName"),
            @Mapping(target = "totalAmount", source = "inboundInfo.totalAmount"),
            @Mapping(target = "status", source = "inboundInfo.status"),
            @Mapping(target = "remark", source = "inboundInfo.remark")
    })
    InboundOrderPO inboundOrderToPO(InboundOrder inboundOrder);

    @Mappings({
            @Mapping(target = "inboundOrderId", source = "inboundOrder.id")
    })
    List<InboundOrderItemPO> inboundOrderItemsToPOs(List<InboundOrderItem> items);

    default List<InboundOrderItemPO> inboundOrderItemsToPOs(InboundOrder inboundOrder) {
        if (inboundOrder == null || inboundOrder.getItems() == null) {
            return null;
        }
        return inboundOrderItemsToPOs(inboundOrder.getItems());
    }

    @Mappings({
            @Mapping(target = "inboundItemInfo", expression = "java(new InboundItemInfo(inboundOrderItemPO.getMaterialId(), inboundOrderItemPO.getInboundQuantity(), inboundOrderItemPO.getActualUnitPrice(), inboundOrderItemPO.getSubtotal(), inboundOrderItemPO.getBatchNo(), inboundOrderItemPO.getLocationNo()))")
    })
    InboundOrderItem inboundOrderItemPOToEntity(InboundOrderItemPO inboundOrderItemPO);

    List<InboundOrderItem> inboundOrderItemPOsToEntities(List<InboundOrderItemPO> inboundOrderItemPOs);

    @Mappings({
            @Mapping(target = "materialId", source = "inboundItemInfo.materialId"),
            @Mapping(target = "inboundQuantity", source = "inboundItemInfo.inboundQuantity"),
            @Mapping(target = "actualUnitPrice", source = "inboundItemInfo.actualUnitPrice"),
            @Mapping(target = "subtotal", source = "inboundItemInfo.subtotal"),
            @Mapping(target = "batchNo", source = "inboundItemInfo.batchNo"),
            @Mapping(target = "locationNo", source = "inboundItemInfo.locationNo")
    })
    InboundOrderItemPO inboundOrderItemToPO(InboundOrderItem inboundOrderItem);
}
