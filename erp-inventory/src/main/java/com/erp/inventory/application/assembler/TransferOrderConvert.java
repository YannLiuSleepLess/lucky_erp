package com.erp.inventory.application.assembler;

import com.erp.inventory.domain.dto.TransferOrderItemReqDTO;
import com.erp.inventory.domain.dto.TransferOrderItemRespDTO;
import com.erp.inventory.domain.dto.TransferOrderReqDTO;
import com.erp.inventory.domain.dto.TransferOrderRespDTO;
import com.erp.inventory.domain.entity.TransferOrder;
import com.erp.inventory.domain.entity.TransferOrderItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TransferOrderConvert {
    TransferOrderConvert INSTANCE = Mappers.getMapper(TransferOrderConvert.class);

    @Mappings({
            @Mapping(source = "transferNo", target = "transferInfo.transferNo"),
            @Mapping(source = "transferDate", target = "transferInfo.transferDate"),
            @Mapping(source = "sourceWarehouseId", target = "transferInfo.sourceWarehouseId"),
            @Mapping(source = "targetWarehouseId", target = "transferInfo.targetWarehouseId"),
            @Mapping(source = "sourceWarehouseName", target = "transferInfo.sourceWarehouseName"),
            @Mapping(source = "targetWarehouseName", target = "transferInfo.targetWarehouseName"),
            @Mapping(source = "status", target = "transferInfo.status"),
            @Mapping(source = "remark", target = "transferInfo.remark"),
            @Mapping(target = "items", source = "items")
    })
    TransferOrder transferOrderReqDTOToEntityConvert(TransferOrderReqDTO transferOrderReqDTO);

    @Mappings({
            @Mapping(target = "tenantId", source = "tenantId"),
            @Mapping(target = "transferNo", source = "transferInfo.transferNo"),
            @Mapping(target = "transferDate", source = "transferInfo.transferDate"),
            @Mapping(target = "sourceWarehouseId", source = "transferInfo.sourceWarehouseId"),
            @Mapping(target = "targetWarehouseId", source = "transferInfo.targetWarehouseId"),
            @Mapping(target = "sourceWarehouseName", source = "transferInfo.sourceWarehouseName"),
            @Mapping(target = "targetWarehouseName", source = "transferInfo.targetWarehouseName"),
            @Mapping(target = "status", source = "transferInfo.status"),
            @Mapping(target = "remark", source = "transferInfo.remark"),
            @Mapping(target = "items", source = "items")
    })
    TransferOrderRespDTO transferOrderToDTO(TransferOrder transferOrder);

    /**
     * 转换调拨明细实体列表为响应DTO列表
     * <p>MapStruct自动生成实现</p>
     */
    List<TransferOrderItemRespDTO> convertItemRespList(List<TransferOrderItem> items);

    @Mappings({
            @Mapping(target = "transferItemInfo.materialId", source = "materialId"),
            @Mapping(target = "transferItemInfo.transferQuantity", source = "transferQuantity"),
            @Mapping(target = "transferItemInfo.batchNo", ignore = true),
            @Mapping(target = "transferItemInfo.locationNo", ignore = true)
    })
    TransferOrderItem transferOrderItemReqDTOToEntity(TransferOrderItemReqDTO itemDTO);

    @Mappings({
            @Mapping(target = "transferOrderId", source = "transferOrderId"),
            @Mapping(target = "materialId", source = "transferItemInfo.materialId"),
            @Mapping(target = "transferQuantity", source = "transferItemInfo.transferQuantity")
    })
    TransferOrderItemRespDTO transferOrderItemToRespDTO(TransferOrderItem item);
}
