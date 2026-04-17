package com.erp.inventory.application.assembler;

import com.erp.inventory.application.dto.TransferOrderItemReqDTO;
import com.erp.inventory.application.dto.TransferOrderItemRespDTO;
import com.erp.inventory.application.dto.TransferOrderReqDTO;
import com.erp.inventory.application.dto.TransferOrderRespDTO;
import com.erp.inventory.domain.entity.TransferOrder;
import com.erp.inventory.domain.entity.TransferOrderItem;
import com.erp.inventory.domain.entity.valueobject.TransferInfo;
import com.erp.inventory.domain.entity.valueobject.TransferItemInfo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Mapper(componentModel = "spring")
public interface TransferOrderConvert {
    TransferOrderConvert INSTANCE = Mappers.getMapper(TransferOrderConvert.class);

    @Mappings({
            @Mapping(target = "tenantId", source = "tenantId"),
            @Mapping(target = "transferInfo", expression = "java(buildTransferInfo(transferOrderReqDTO))"),
            @Mapping(target = "items", expression = "java(convertItemList(transferOrderReqDTO.getItems()))")
    })
    TransferOrder transferOrderReqDTOToEntityConvert(TransferOrderReqDTO transferOrderReqDTO);

    @Mappings({
            @Mapping(target = "tenantId", source = "tenantId"),
            @Mapping(target = "transferNo", source = "transferInfo.transferNo"),
            @Mapping(target = "transferDate", source = "transferInfo.transferDate"),
            @Mapping(target = "sourceWarehouseId", source = "transferInfo.sourceWarehouseId"),
            @Mapping(target = "targetWarehouseId", source = "transferInfo.targetWarehouseId"),
            @Mapping(target = "status", source = "transferInfo.status"),
            @Mapping(target = "remark", source = "transferInfo.remark"),
            @Mapping(target = "items", expression = "java(convertItemRespList(transferOrder.getItems()))")
    })
    TransferOrderRespDTO transferOrderToDTO(TransferOrder transferOrder);

    default TransferInfo buildTransferInfo(TransferOrderReqDTO dto) {
        if (dto == null) {
            return null;
        }
        return new TransferInfo(
                dto.getTransferNo(),
                dto.getTransferDate(),
                dto.getSourceWarehouseId(),
                dto.getTargetWarehouseId(),
                dto.getStatus(),
                dto.getRemark()
        );
    }

    default List<TransferOrderItem> convertItemList(List<TransferOrderItemReqDTO> itemDTOs) {
        if (CollectionUtils.isEmpty(itemDTOs)) {
            return Collections.emptyList();
        }
        List<TransferOrderItem> items = new ArrayList<>();
        for (TransferOrderItemReqDTO itemDTO : itemDTOs) {
            items.add(transferOrderItemReqDTOToEntity(itemDTO));
        }
        return items;
    }

    @Mappings({
            @Mapping(target = "transferOrderId", source = "transferOrderId"),
            @Mapping(target = "transferItemInfo", expression = "java(buildTransferItemInfo(itemDTO))")
    })
    TransferOrderItem transferOrderItemReqDTOToEntity(TransferOrderItemReqDTO itemDTO);

    default TransferItemInfo buildTransferItemInfo(TransferOrderItemReqDTO dto) {
        if (dto == null) {
            return null;
        }
        return new TransferItemInfo(
                dto.getMaterialId(),
                dto.getTransferQuantity(),
                null, // batchNo
                null  // locationNo
        );
    }

    default List<TransferOrderItemRespDTO> convertItemRespList(List<TransferOrderItem> items) {
        if (CollectionUtils.isEmpty(items)) {
            return Collections.emptyList();
        }
        List<TransferOrderItemRespDTO> itemDTOs = new ArrayList<>();
        for (TransferOrderItem item : items) {
            itemDTOs.add(transferOrderItemToRespDTO(item));
        }
        return itemDTOs;
    }

    @Mappings({
            @Mapping(target = "transferOrderId", source = "transferOrderId"),
            @Mapping(target = "materialId", source = "transferItemInfo.materialId"),
            @Mapping(target = "transferQuantity", source = "transferItemInfo.transferQuantity")
    })
    TransferOrderItemRespDTO transferOrderItemToRespDTO(TransferOrderItem item);
}
