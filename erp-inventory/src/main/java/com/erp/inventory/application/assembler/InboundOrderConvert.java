package com.erp.inventory.application.assembler;

import com.erp.inventory.domain.dto.InboundOrderItemReqDTO;
import com.erp.inventory.domain.dto.InboundOrderItemRespDTO;
import com.erp.inventory.domain.dto.InboundOrderReqDTO;
import com.erp.inventory.domain.dto.InboundOrderRespDTO;
import com.erp.inventory.domain.entity.InboundOrder;
import com.erp.inventory.domain.entity.InboundOrderItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface InboundOrderConvert {
    InboundOrderConvert INSTANCE = Mappers.getMapper(InboundOrderConvert.class);

    @Mappings({
            @Mapping(source = "inboundNo", target = "inboundInfo.inboundNo"),
            @Mapping(source = "inboundDate", target = "inboundInfo.inboundDate"),
            @Mapping(source = "purchaseOrderId", target = "inboundInfo.purchaseOrderId"),
            @Mapping(source = "purchaseOrderNo", target = "inboundInfo.purchaseOrderNo"),
            @Mapping(source = "warehouseId", target = "inboundInfo.warehouseId"),
            @Mapping(source = "warehouseName", target = "inboundInfo.warehouseName"),
            @Mapping(source = "totalAmount", target = "inboundInfo.totalAmount"),
            @Mapping(source = "status", target = "inboundInfo.status"),
            @Mapping(source = "remark", target = "inboundInfo.remark"),
            @Mapping(target = "items", source = "items")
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
            @Mapping(target = "createTime", source = "createTime"),
            @Mapping(target = "items", source = "items")
    })
    InboundOrderRespDTO inboundOrderToDTO(InboundOrder inboundOrder);

    /**
     * 转换入库明细实体列表为响应 DTO列表
     * <p>MapStruct自动生成实现</p>
     */
    List<InboundOrderItemRespDTO> convertItemRespList(List<InboundOrderItem> items);

    @Mappings({
            @Mapping(target = "inboundItemInfo.materialId", source = "materialId"),
            @Mapping(target = "inboundItemInfo.inboundQuantity", source = "inboundQuantity"),
            @Mapping(target = "inboundItemInfo.actualUnitPrice", source = "actualUnitPrice"),
            @Mapping(target = "inboundItemInfo.subtotal", source = "subTotal"),
            @Mapping(target = "inboundItemInfo.batchNo", source = "batchNo"),
            @Mapping(target = "inboundItemInfo.locationNo", ignore = true)
    })
    InboundOrderItem inboundOrderItemReqDTOToEntity(InboundOrderItemReqDTO itemDTO);

    @Mappings({
            @Mapping(target = "inboundOrderId", source = "inboundOrderId"),
            @Mapping(target = "materialId", source = "inboundItemInfo.materialId"),
            @Mapping(target = "inboundQuantity", source = "inboundItemInfo.inboundQuantity"),
            @Mapping(target = "actualUnitPrice", source = "inboundItemInfo.actualUnitPrice")
    })
    InboundOrderItemRespDTO inboundOrderItemToRespDTO(InboundOrderItem item);
}
