package com.erp.inventory.application.assembler;

import com.erp.inventory.application.dto.InboundOrderItemReqDTO;
import com.erp.inventory.application.dto.InboundOrderItemRespDTO;
import com.erp.inventory.application.dto.InboundOrderReqDTO;
import com.erp.inventory.application.dto.InboundOrderRespDTO;
import com.erp.inventory.domain.entity.InboundOrder;
import com.erp.inventory.domain.entity.InboundOrderItem;
import com.erp.inventory.domain.entity.valueobject.InboundInfo;
import com.erp.inventory.domain.entity.valueobject.InboundItemInfo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Mapper(componentModel = "spring")
public interface InboundOrderConvert {
    InboundOrderConvert INSTANCE = Mappers.getMapper(InboundOrderConvert.class);

    @Mappings({
            @Mapping(target = "tenantId", source = "tenantId"),
            @Mapping(target = "inboundInfo", expression = "java(buildInboundInfo(inboundOrderReqDTO))"),
            @Mapping(target = "items", expression = "java(convertItemList(inboundOrderReqDTO.getItems()))")
    })
    InboundOrder inboundOrderReqDTOToEntityConvert(InboundOrderReqDTO inboundOrderReqDTO);

    @Mappings({
            @Mapping(target = "tenantId", source = "tenantId"),
            @Mapping(target = "inboundNo", source = "inboundInfo.inboundNo"),
            @Mapping(target = "inboundDate", source = "inboundInfo.inboundDate"),
            @Mapping(target = "purchaseOrderId", source = "inboundInfo.purchaseOrderId"),
            @Mapping(target = "purchaseOrderNo", source = "inboundInfo.purchaseOrderNo"),
            @Mapping(target = "warehouseId", source = "inboundInfo.warehouseId"),
            @Mapping(target = "warehouseName", source = "inboundInfo.warehouseName"),
            @Mapping(target = "status", source = "inboundInfo.status"),
            @Mapping(target = "remark", source = "inboundInfo.remark"),
            @Mapping(target = "items", expression = "java(convertItemRespList(inboundOrder.getItems()))")
    })
    InboundOrderRespDTO inboundOrderToDTO(InboundOrder inboundOrder);

    default InboundInfo buildInboundInfo(InboundOrderReqDTO dto) {
        if (dto == null) {
            return null;
        }
        return new InboundInfo(
                dto.getInboundNo(),
                dto.getInboundDate(),
                dto.getPurchaseOrderId(),
                dto.getPurchaseOrderNo(),
                dto.getWarehouseId(),
                dto.getWarehouseName(),
                dto.getTotalAmount(),
                dto.getStatus(),
                dto.getRemark()
        );
    }

    default List<InboundOrderItem> convertItemList(List<InboundOrderItemReqDTO> itemDTOs) {
        if (CollectionUtils.isEmpty(itemDTOs)) {
            return Collections.emptyList();
        }
        List<InboundOrderItem> items = new ArrayList<>();
        for (InboundOrderItemReqDTO itemDTO : itemDTOs) {
            items.add(inboundOrderItemReqDTOToEntity(itemDTO));
        }
        return items;
    }

    @Mappings({
            @Mapping(target = "inboundOrderId", source = "inboundOrderId"),
            @Mapping(target = "inboundItemInfo", expression = "java(buildInboundItemInfo(itemDTO))")
    })
    InboundOrderItem inboundOrderItemReqDTOToEntity(InboundOrderItemReqDTO itemDTO);

    default InboundItemInfo buildInboundItemInfo(InboundOrderItemReqDTO dto) {
        if (dto == null) {
            return null;
        }
        return new InboundItemInfo(
                dto.getMaterialId(),
                dto.getInboundQuantity(),
                dto.getActualUnitPrice(),
                dto.getSubTotal(), // ✅ 直接从DTO映射
                null, // batchNo
                null  // locationNo
        );
    }

    default List<InboundOrderItemRespDTO> convertItemRespList(List<InboundOrderItem> items) {
        if (CollectionUtils.isEmpty(items)) {
            return Collections.emptyList();
        }
        List<InboundOrderItemRespDTO> itemDTOs = new ArrayList<>();
        for (InboundOrderItem item : items) {
            itemDTOs.add(inboundOrderItemToRespDTO(item));
        }
        return itemDTOs;
    }

    @Mappings({
            @Mapping(target = "inboundOrderId", source = "inboundOrderId"),
            @Mapping(target = "materialId", source = "inboundItemInfo.materialId"),
            @Mapping(target = "inboundQuantity", source = "inboundItemInfo.inboundQuantity"),
            @Mapping(target = "actualUnitPrice", source = "inboundItemInfo.actualUnitPrice")
    })
    InboundOrderItemRespDTO inboundOrderItemToRespDTO(InboundOrderItem item);
}
