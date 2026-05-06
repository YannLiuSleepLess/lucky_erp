package com.erp.inventory.application.assembler;

import com.erp.inventory.domain.dto.OutboundOrderItemReqDTO;
import com.erp.inventory.domain.dto.OutboundOrderItemRespDTO;
import com.erp.inventory.domain.dto.OutboundOrderReqDTO;
import com.erp.inventory.domain.dto.OutboundOrderRespDTO;
import com.erp.inventory.domain.entity.OutboundOrder;
import com.erp.inventory.domain.entity.OutboundOrderItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface OutboundOrderConvert {
    OutboundOrderConvert INSTANCE = Mappers.getMapper(OutboundOrderConvert.class);

    @Mappings({
            @Mapping(source = "outboundNo", target = "outboundInfo.outboundNo"),
            @Mapping(source = "outboundDate", target = "outboundInfo.outboundDate"),
            @Mapping(source = "saleOrderId", target = "outboundInfo.saleOrderId"),
            @Mapping(source = "saleOrderNo", target = "outboundInfo.saleOrderNo"),
            @Mapping(source = "warehouseId", target = "outboundInfo.warehouseId"),
            @Mapping(source = "warehouseName", target = "outboundInfo.warehouseName"),
            @Mapping(source = "totalAmount", target = "outboundInfo.totalAmount"),
            @Mapping(source = "status", target = "outboundInfo.status"),
            @Mapping(source = "remark", target = "outboundInfo.remark"),
            @Mapping(target = "items", source = "items")
    })
    OutboundOrder outboundOrderReqDTOToEntityConvert(OutboundOrderReqDTO outboundOrderReqDTO);

    @Mappings({
            @Mapping(target = "tenantId", source = "tenantId"),
            @Mapping(target = "outboundNo", source = "outboundInfo.outboundNo"),
            @Mapping(target = "outboundDate", source = "outboundInfo.outboundDate"),
            @Mapping(target = "saleOrderId", source = "outboundInfo.saleOrderId"),
            @Mapping(target = "saleOrderNo", source = "outboundInfo.saleOrderNo"),
            @Mapping(target = "warehouseId", source = "outboundInfo.warehouseId"),
            @Mapping(target = "warehouseName", source = "outboundInfo.warehouseName"),
            @Mapping(target = "status", source = "outboundInfo.status"),
            @Mapping(target = "remark", source = "outboundInfo.remark"),
            @Mapping(target = "createTime", source = "createTime"),
            @Mapping(target = "items", source = "items")
    })
    OutboundOrderRespDTO outboundOrderToDTO(OutboundOrder outboundOrder);

    /**
     * 转换出库明细实体列表为响应DTO列表
     * <p>MapStruct自动生成实现</p>
     */
    List<OutboundOrderItemRespDTO> convertItemRespList(List<OutboundOrderItem> items);

    @Mappings({
            @Mapping(target = "outboundItemInfo.materialId", source = "materialId"),
            @Mapping(target = "outboundItemInfo.outboundQuantity", source = "outboundQuantity"),
            @Mapping(target = "outboundItemInfo.unitPrice", source = "unitPrice"),
            @Mapping(target = "outboundItemInfo.subtotal", source = "subtotal"),
            @Mapping(target = "outboundItemInfo.batchNo", ignore = true),
            @Mapping(target = "outboundItemInfo.locationNo", ignore = true)
    })
    OutboundOrderItem outboundOrderItemReqDTOToEntity(OutboundOrderItemReqDTO itemDTO);

    @Mappings({
            @Mapping(target = "outboundOrderId", source = "outboundOrderId"),
            @Mapping(target = "materialId", source = "outboundItemInfo.materialId"),
            @Mapping(target = "outboundQuantity", source = "outboundItemInfo.outboundQuantity"),
            @Mapping(target = "unitPrice", source = "outboundItemInfo.unitPrice"),
            @Mapping(target = "subtotal", source = "outboundItemInfo.subtotal")
    })
    OutboundOrderItemRespDTO outboundOrderItemToRespDTO(OutboundOrderItem item);
}
