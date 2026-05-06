package com.erp.inventory.application.assembler;

import com.erp.inventory.domain.dto.resp.InboundOrderItemDTO;
import com.erp.inventory.domain.entity.InboundOrder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 入库单分页响应转换器
 * 用于将InboundOrder领域实体转换为分页响应ItemDTO
 *
 * @author ERP Team
 */
@Mapper
public interface InboundOrderPageConvert {
    InboundOrderPageConvert INSTANCE = Mappers.getMapper(InboundOrderPageConvert.class);

    /**
     * 将InboundOrder实体列表转换为分页响应项DTO列表
     *
     * @param inboundOrders 入库单实体列表
     * @return 入库单分页响应项DTO列表
     */
    List<InboundOrderItemDTO> inboundOrderListToItemDTOList(List<InboundOrder> inboundOrders);

    /**
     * 将单个InboundOrder实体转换为分页响应项DTO
     *
     * @param inboundOrder 入库单实体
     * @return 入库单分页响应项DTO
     */
    @Mapping(target = "inboundNo", source = "inboundInfo.inboundNo")
    @Mapping(target = "inboundDate", source = "inboundInfo.inboundDate")
    @Mapping(target = "purchaseOrderId", source = "inboundInfo.purchaseOrderId")
    @Mapping(target = "purchaseOrderNo", source = "inboundInfo.purchaseOrderNo")
    @Mapping(target = "warehouseId", source = "inboundInfo.warehouseId")
    @Mapping(target = "warehouseName", source = "inboundInfo.warehouseName")
    @Mapping(target = "totalAmount", source = "inboundInfo.totalAmount")
    @Mapping(target = "status", source = "inboundInfo.status")
    @Mapping(target = "remark", source = "inboundInfo.remark")
    @Mapping(target = "createTime", source = "createTime")
    InboundOrderItemDTO inboundOrderToItemDTO(InboundOrder inboundOrder);
}
