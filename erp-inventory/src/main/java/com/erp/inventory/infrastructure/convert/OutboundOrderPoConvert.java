package com.erp.inventory.infrastructure.convert;

import com.erp.inventory.domain.entity.OutboundOrder;
import com.erp.inventory.domain.entity.OutboundOrderItem;
import com.erp.inventory.infrastructure.po.OutboundOrderItemPO;
import com.erp.inventory.infrastructure.po.OutboundOrderPO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface OutboundOrderPoConvert {
    OutboundOrderPoConvert INSTANCE = Mappers.getMapper(OutboundOrderPoConvert.class);

    @Mappings({
            @Mapping(target = "items", ignore = true),
            @Mapping(target = "outboundInfo", expression = "java(new OutboundInfo(outboundOrderPO.getOutboundNo(), outboundOrderPO.getOutboundDate(), outboundOrderPO.getSaleOrderId(), outboundOrderPO.getWarehouseId(), outboundOrderPO.getTotalAmount(), outboundOrderPO.getStatus(), outboundOrderPO.getRemark()))")
    })
    OutboundOrder outboundOrderPOToEntity(OutboundOrderPO outboundOrderPO);

    @Mappings({
            @Mapping(target = "items", source = "items")
    })
    default OutboundOrder outboundOrderPOToEntity(OutboundOrderPO outboundOrderPO, List<OutboundOrderItemPO> outboundOrderItemPOs) {
        OutboundOrder outboundOrder = outboundOrderPOToEntity(outboundOrderPO);
        if (outboundOrderItemPOs != null && !outboundOrderItemPOs.isEmpty()) {
            outboundOrder.setItems(outboundOrderItemPOsToEntities(outboundOrderItemPOs));
        }
        return outboundOrder;
    }

    @Mappings({
            @Mapping(target = "outboundNo", source = "outboundInfo.outboundNo"),
            @Mapping(target = "outboundDate", source = "outboundInfo.outboundDate"),
            @Mapping(target = "saleOrderId", source = "outboundInfo.saleOrderId"),
            @Mapping(target = "warehouseId", source = "outboundInfo.warehouseId"),
            @Mapping(target = "status", source = "outboundInfo.status"),
            @Mapping(target = "totalAmount", source = "outboundInfo.totalAmount"),
            @Mapping(target = "remark", source = "outboundInfo.remark")
    })
    OutboundOrderPO outboundOrderToPO(OutboundOrder outboundOrder);

    @Mappings({
            @Mapping(target = "outboundOrderId", source = "outboundOrder.id")
    })
    List<OutboundOrderItemPO> outboundOrderItemsToPOs(List<OutboundOrderItem> items);

    default List<OutboundOrderItemPO> outboundOrderItemsToPOs(OutboundOrder outboundOrder) {
        if (outboundOrder == null || outboundOrder.getItems() == null) {
            return null;
        }
        return outboundOrderItemsToPOs(outboundOrder.getItems());
    }

    @Mappings({
            @Mapping(target = "outboundItemInfo", expression = "java(new OutboundItemInfo(outboundOrderItemPO.getMaterialId(), outboundOrderItemPO.getOutboundQuantity(), outboundOrderItemPO.getUnitPrice(), outboundOrderItemPO.getSubtotal(), outboundOrderItemPO.getBatchNo(), outboundOrderItemPO.getLocationNo()))")
    })
    OutboundOrderItem outboundOrderItemPOToEntity(OutboundOrderItemPO outboundOrderItemPO);

    List<OutboundOrderItem> outboundOrderItemPOsToEntities(List<OutboundOrderItemPO> outboundOrderItemPOs);

    @Mappings({
            @Mapping(target = "materialId", source = "outboundItemInfo.materialId"),
            @Mapping(target = "outboundQuantity", source = "outboundItemInfo.outboundQuantity"),
            @Mapping(target = "unitPrice", source = "outboundItemInfo.unitPrice"),
            @Mapping(target = "subtotal", source = "outboundItemInfo.subtotal"),
            @Mapping(target = "batchNo", source = "outboundItemInfo.batchNo"),
            @Mapping(target = "locationNo", source = "outboundItemInfo.locationNo")
    })
    OutboundOrderItemPO outboundOrderItemToPO(OutboundOrderItem outboundOrderItem);
}
