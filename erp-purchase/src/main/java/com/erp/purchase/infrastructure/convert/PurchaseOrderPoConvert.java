package com.erp.purchase.infrastructure.convert;

import com.erp.purchase.domain.entity.PurchaseOrder;
import com.erp.purchase.domain.entity.PurchaseOrderItem;
import com.erp.purchase.infrastructure.po.PurchaseOrderItemPO;
import com.erp.purchase.infrastructure.po.PurchaseOrderPO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface PurchaseOrderPoConvert {
    PurchaseOrderPoConvert INSTANCE = Mappers.getMapper(PurchaseOrderPoConvert.class);

    @Mappings({
            @Mapping(target = "items", ignore = true),
            @Mapping(target = "orderInfo", expression = "java(new OrderInfo(purchaseOrderPO.getOrderNo(), purchaseOrderPO.getPurchaseDate(), purchaseOrderPO.getSupplierId(), purchaseOrderPO.getSupplierName(), purchaseOrderPO.getStatus(), purchaseOrderPO.getTotalAmount(), purchaseOrderPO.getRemark(), purchaseOrderPO.getSourceApplyId()))")
    })
    PurchaseOrder purchaseOrderPOToEntity(PurchaseOrderPO purchaseOrderPO);

    @Mappings({
            @Mapping(target = "items", source = "items")
    })
    default PurchaseOrder purchaseOrderPOToEntity(PurchaseOrderPO purchaseOrderPO, List<PurchaseOrderItemPO> purchaseOrderItemPOs) {
        PurchaseOrder purchaseOrder = purchaseOrderPOToEntity(purchaseOrderPO);
        if (purchaseOrderItemPOs != null && !purchaseOrderItemPOs.isEmpty()) {
            purchaseOrder.setItems(purchaseOrderItemPOsToEntities(purchaseOrderItemPOs));
        }
        return purchaseOrder;
    }

    @Mappings({
            @Mapping(target = "orderNo", source = "orderInfo.orderNo"),
            @Mapping(target = "purchaseDate", source = "orderInfo.purchaseDate"),
            @Mapping(target = "supplierId", source = "orderInfo.supplierId"),
            @Mapping(target = "supplierName", source = "orderInfo.supplierName"),
            @Mapping(target = "status", source = "orderInfo.status"),
            @Mapping(target = "totalAmount", source = "orderInfo.totalAmount"),
            @Mapping(target = "remark", source = "orderInfo.remark"),
            @Mapping(target = "sourceApplyId", source = "orderInfo.sourceApplyId")
    })
    PurchaseOrderPO purchaseOrderToPO(PurchaseOrder purchaseOrder);

    @Mappings({
            @Mapping(target = "purchaseOrderId", source = "purchaseOrder.id")
    })
    List<PurchaseOrderItemPO> purchaseOrderItemsToPOs(List<PurchaseOrderItem> items);

    default List<PurchaseOrderItemPO> purchaseOrderItemsToPOs(PurchaseOrder purchaseOrder) {
        if (purchaseOrder == null || purchaseOrder.getItems() == null) {
            return null;
        }
        return purchaseOrderItemsToPOs(purchaseOrder.getItems());
    }

    @Mappings({
            @Mapping(target = "orderItemInfo", expression = "java(new OrderItemInfo(purchaseOrderItemPO.getMaterialId(), purchaseOrderItemPO.getQuantity(), purchaseOrderItemPO.getUnitPrice(), purchaseOrderItemPO.getSubtotal()))")
    })
    PurchaseOrderItem purchaseOrderItemPOToEntity(PurchaseOrderItemPO purchaseOrderItemPO);

    List<PurchaseOrderItem> purchaseOrderItemPOsToEntities(List<PurchaseOrderItemPO> purchaseOrderItemPOs);

    @Mappings({
            @Mapping(target = "materialId", source = "orderItemInfo.materialId"),
            @Mapping(target = "quantity", source = "orderItemInfo.quantity"),
            @Mapping(target = "unitPrice", source = "orderItemInfo.unitPrice"),
            @Mapping(target = "subtotal", source = "orderItemInfo.subtotal")
    })
    PurchaseOrderItemPO purchaseOrderItemToPO(PurchaseOrderItem purchaseOrderItem);
}
