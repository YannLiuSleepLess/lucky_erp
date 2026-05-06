package com.erp.purchase.application.assembler;

import com.erp.purchase.domain.dto.*;
import com.erp.purchase.domain.entity.PurchaseOrder;
import com.erp.purchase.domain.entity.PurchaseOrderItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface PurchaseOrderConvert {
    PurchaseOrderConvert INSTANCE = Mappers.getMapper(PurchaseOrderConvert.class);

    @Mappings({
            @Mapping(target = "tenantId", ignore = true),
            @Mapping(target = "orderInfo.orderNo", source = "orderNo"),
            @Mapping(target = "orderInfo.purchaseDate", source = "purchaseDate"),
            @Mapping(target = "orderInfo.supplierId", source = "supplierId"),
            @Mapping(target = "orderInfo.supplierName", source = "supplierName"),
            @Mapping(target = "orderInfo.status", source = "status"),
            @Mapping(target = "orderInfo.totalAmount", source = "totalAmount"),
            @Mapping(target = "orderInfo.remark", source = "remark"),
            @Mapping(target = "orderInfo.sourceApplyId", source = "sourceApplyId"),
            @Mapping(target = "items", source = "items")
    })
    PurchaseOrder purchaseOrderReqDTOToEntityConvert(PurchaseOrderReqDTO purchaseOrderReqDTO);

    @Mappings({
            @Mapping(target = "orderNo", source = "orderInfo.orderNo"),
            @Mapping(target = "purchaseDate", source = "orderInfo.purchaseDate"),
            @Mapping(target = "supplierId", source = "orderInfo.supplierId"),
            @Mapping(target = "supplierName", source = "orderInfo.supplierName"),
            @Mapping(target = "status", source = "orderInfo.status"),
            @Mapping(target = "totalAmount", source = "orderInfo.totalAmount"),
            @Mapping(target = "remark", source = "orderInfo.remark")
    })
    PurchaseOrderRespDTO purchaseOrderToDTO(PurchaseOrder purchaseOrder);


    @Mappings({
            @Mapping(target = "purchaseOrderId", source = "purchaseOrderId"),
            @Mapping(target = "orderItemInfo.materialId", source = "materialId"),
            @Mapping(target = "orderItemInfo.quantity", source = "quantity"),
            @Mapping(target = "orderItemInfo.unitPrice", source = "unitPrice"),
            @Mapping(target = "orderItemInfo.subtotal", source = "subtotal")
    })
    PurchaseOrderItem purchaseOrderItemReqDTOToEntity(PurchaseOrderItemReqDTO itemDTO);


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
