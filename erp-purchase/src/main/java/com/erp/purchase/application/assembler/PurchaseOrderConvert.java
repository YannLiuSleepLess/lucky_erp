package com.erp.purchase.application.assembler;

import com.erp.purchase.application.dto.*;
import com.erp.purchase.domain.entity.PurchaseOrder;
import com.erp.purchase.domain.entity.PurchaseOrderItem;
import com.erp.purchase.domain.entity.valueobject.OrderInfo;
import com.erp.purchase.domain.entity.valueobject.OrderItemInfo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Mapper(componentModel = "spring")
public interface PurchaseOrderConvert {
    PurchaseOrderConvert INSTANCE = Mappers.getMapper(PurchaseOrderConvert.class);

    @Mappings({
            @Mapping(target = "tenantId", ignore = true),
            @Mapping(target = "orderInfo", expression = "java(buildOrderInfo(purchaseOrderReqDTO))"),
            @Mapping(target = "items", expression = "java(convertOrderItemList(purchaseOrderReqDTO.getItems()))")
    })
    PurchaseOrder purchaseOrderReqDTOToEntityConvert(PurchaseOrderReqDTO purchaseOrderReqDTO);

    @Mappings({
            @Mapping(target = "orderNo", source = "orderInfo.orderNo"),
            @Mapping(target = "purchaseDate", source = "orderInfo.purchaseDate"),
            @Mapping(target = "supplierId", source = "orderInfo.supplierId"),
            @Mapping(target = "supplierName", source = "orderInfo.supplierName"),
            @Mapping(target = "status", source = "orderInfo.status"),
            @Mapping(target = "totalAmount", source = "orderInfo.totalAmount"),
            @Mapping(target = "remark", source = "orderInfo.remark"),
            @Mapping(target = "items", expression = "java(convertOrderItemRespList(purchaseOrder.getItems()))")
    })
    PurchaseOrderRespDTO purchaseOrderToDTO(PurchaseOrder purchaseOrder);

    default OrderInfo buildOrderInfo(PurchaseOrderReqDTO dto) {
        if (dto == null) {
            return null;
        }
        return new OrderInfo(
                dto.getOrderNo(),
                dto.getPurchaseDate(),
                dto.getSupplierId(),
                dto.getSupplierName(),
                dto.getStatus(),
                dto.getTotalAmount(),
                dto.getRemark(),
                dto.getSourceApplyId()
        );
    }

    default List<PurchaseOrderItem> convertOrderItemList(List<PurchaseOrderItemReqDTO> itemDTOs) {
        if (itemDTOs == null) {
            return new ArrayList<>();
        }
        List<PurchaseOrderItem> items = new ArrayList<>();
        for (PurchaseOrderItemReqDTO itemDTO : itemDTOs) {
            items.add(purchaseOrderItemReqDTOToEntity(itemDTO));
        }
        return items;
    }

    @Mappings({
            @Mapping(target = "purchaseOrderId", source = "purchaseOrderId"),
            @Mapping(target = "orderItemInfo", expression = "java(buildOrderItemInfo(itemDTO))")
    })
    PurchaseOrderItem purchaseOrderItemReqDTOToEntity(PurchaseOrderItemReqDTO itemDTO);

    default OrderItemInfo buildOrderItemInfo(PurchaseOrderItemReqDTO dto) {
        if (dto == null) {
            return null;
        }
        BigDecimal subtotal = dto.getSubtotal();
        if (subtotal == null && dto.getQuantity() != null && dto.getUnitPrice() != null) {
            subtotal = dto.getUnitPrice().multiply(dto.getQuantity());
        }
        return new OrderItemInfo(
                dto.getMaterialId(),
                dto.getQuantity(),
                dto.getUnitPrice(),
                subtotal
        );
    }

    default List<PurchaseOrderItemRespDTO> convertOrderItemRespList(List<PurchaseOrderItem> items) {
        if (items == null) {
            return new ArrayList<>();
        }
        List<PurchaseOrderItemRespDTO> itemDTOs = new ArrayList<>();
        for (PurchaseOrderItem item : items) {
            itemDTOs.add(purchaseOrderItemToRespDTO(item));
        }
        return itemDTOs;
    }

    @Mappings({
            @Mapping(target = "purchaseOrderId", source = "purchaseOrderId"),
            @Mapping(target = "materialId", source = "orderItemInfo.materialId"),
            @Mapping(target = "quantity", source = "orderItemInfo.quantity"),
            @Mapping(target = "unitPrice", source = "orderItemInfo.unitPrice"),
            @Mapping(target = "subtotal", source = "orderItemInfo.subtotal")
    })
    PurchaseOrderItemRespDTO purchaseOrderItemToRespDTO(PurchaseOrderItem item);

    /**
     * 将PurchaseOrderRespDTO转换为PurchaseOrderItemDTO（用于分页查询列表项）
     *
     * @param respDTO 采购订单响应DTO
     * @return 采购订单项DTO
     */
    @Mappings({
            @Mapping(target = "id", source = "id"),
            @Mapping(target = "orderNo", source = "orderNo"),
            @Mapping(target = "purchaseDate", source = "purchaseDate"),
            @Mapping(target = "supplierId", source = "supplierId"),
            @Mapping(target = "supplierName", source = "supplierName"),
            @Mapping(target = "status", source = "status"),
            @Mapping(target = "totalAmount", source = "totalAmount"),
            @Mapping(target = "remark", source = "remark"),
            @Mapping(target = "createTime", source = "createTime")
    })
    PurchaseOrderItemDTO purchaseOrderRespDTOToItemDTO(PurchaseOrderRespDTO respDTO);
}
