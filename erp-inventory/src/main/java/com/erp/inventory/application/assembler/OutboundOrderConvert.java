package com.erp.inventory.application.assembler;

import com.erp.inventory.application.dto.OutboundOrderItemReqDTO;
import com.erp.inventory.application.dto.OutboundOrderItemRespDTO;
import com.erp.inventory.application.dto.OutboundOrderReqDTO;
import com.erp.inventory.application.dto.OutboundOrderRespDTO;
import com.erp.inventory.domain.entity.OutboundOrder;
import com.erp.inventory.domain.entity.OutboundOrderItem;
import com.erp.inventory.domain.entity.valueobject.OutboundInfo;
import com.erp.inventory.domain.entity.valueobject.OutboundItemInfo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Mapper(componentModel = "spring")
public interface OutboundOrderConvert {
    OutboundOrderConvert INSTANCE = Mappers.getMapper(OutboundOrderConvert.class);

    @Mappings({
            @Mapping(target = "tenantId", source = "tenantId"),
            @Mapping(target = "outboundInfo", expression = "java(buildOutboundInfo(outboundOrderReqDTO))"),
            @Mapping(target = "items", expression = "java(convertItemList(outboundOrderReqDTO.getItems()))")
    })
    OutboundOrder outboundOrderReqDTOToEntityConvert(OutboundOrderReqDTO outboundOrderReqDTO);

    @Mappings({
            @Mapping(target = "tenantId", source = "tenantId"),
            @Mapping(target = "outboundNo", source = "outboundInfo.outboundNo"),
            @Mapping(target = "outboundDate", source = "outboundInfo.outboundDate"),
            @Mapping(target = "saleOrderId", source = "outboundInfo.saleOrderId"),
            @Mapping(target = "warehouseId", source = "outboundInfo.warehouseId"),
            @Mapping(target = "status", source = "outboundInfo.status"),
            @Mapping(target = "remark", source = "outboundInfo.remark"),
            @Mapping(target = "items", expression = "java(convertItemRespList(outboundOrder.getItems()))")
    })
    OutboundOrderRespDTO outboundOrderToDTO(OutboundOrder outboundOrder);

    default OutboundInfo buildOutboundInfo(OutboundOrderReqDTO dto) {
        if (dto == null) {
            return null;
        }
        return new OutboundInfo(
                dto.getOutboundNo(),
                dto.getOutboundDate(),
                dto.getSaleOrderId(),
                dto.getWarehouseId(),
                null, // totalAmount
                dto.getStatus(),
                dto.getRemark()
        );
    }

    default List<OutboundOrderItem> convertItemList(List<OutboundOrderItemReqDTO> itemDTOs) {
        if (CollectionUtils.isEmpty(itemDTOs)) {
            return Collections.emptyList();
        }
        List<OutboundOrderItem> items = new ArrayList<>();
        for (OutboundOrderItemReqDTO itemDTO : itemDTOs) {
            items.add(outboundOrderItemReqDTOToEntity(itemDTO));
        }
        return items;
    }

    @Mappings({
            @Mapping(target = "outboundOrderId", source = "outboundOrderId"),
            @Mapping(target = "outboundItemInfo", expression = "java(buildOutboundItemInfo(itemDTO))")
    })
    OutboundOrderItem outboundOrderItemReqDTOToEntity(OutboundOrderItemReqDTO itemDTO);

    default OutboundItemInfo buildOutboundItemInfo(OutboundOrderItemReqDTO dto) {
        if (dto == null) {
            return null;
        }
        return new OutboundItemInfo(
                dto.getMaterialId(),
                dto.getOutboundQuantity(),
                null, // unitPrice
                null, // subtotal
                null, // batchNo
                null  // locationNo
        );
    }

    default List<OutboundOrderItemRespDTO> convertItemRespList(List<OutboundOrderItem> items) {
        if (CollectionUtils.isEmpty(items)) {
            return Collections.emptyList();
        }
        List<OutboundOrderItemRespDTO> itemDTOs = new ArrayList<>();
        for (OutboundOrderItem item : items) {
            itemDTOs.add(outboundOrderItemToRespDTO(item));
        }
        return itemDTOs;
    }

    @Mappings({
            @Mapping(target = "outboundOrderId", source = "outboundOrderId"),
            @Mapping(target = "materialId", source = "outboundItemInfo.materialId"),
            @Mapping(target = "outboundQuantity", source = "outboundItemInfo.outboundQuantity")
    })
    OutboundOrderItemRespDTO outboundOrderItemToRespDTO(OutboundOrderItem item);
}
