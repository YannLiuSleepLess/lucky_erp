package com.erp.inventory.application.assembler;

import com.erp.inventory.domain.dto.resp.OutboundOrderItemDTO;
import com.erp.inventory.domain.entity.OutboundOrder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 出库单分页响应转换器
 * 用于将OutboundOrder领域实体转换为分页响应ItemDTO
 *
 * @author ERP Team
 */
@Mapper
public interface OutboundOrderPageConvert {
    OutboundOrderPageConvert INSTANCE = Mappers.getMapper(OutboundOrderPageConvert.class);

    /**
     * 将OutboundOrder实体列表转换为分页响应项DTO列表
     *
     * @param outboundOrders 出库单实体列表
     * @return 出库单分页响应项DTO列表
     */
    List<OutboundOrderItemDTO> outboundOrderListToItemDTOList(List<OutboundOrder> outboundOrders);

    /**
     * 将单个OutboundOrder实体转换为分页响应项DTO
     *
     * @param outboundOrder 出库单实体
     * @return 出库单分页响应项DTO
     */
    @Mapping(target = "outboundNo", source = "outboundInfo.outboundNo")
    @Mapping(target = "outboundDate", source = "outboundInfo.outboundDate")
    @Mapping(target = "saleOrderId", source = "outboundInfo.saleOrderId")
    @Mapping(target = "saleOrderNo", source = "outboundInfo.saleOrderNo")
    @Mapping(target = "warehouseId", source = "outboundInfo.warehouseId")
    @Mapping(target = "warehouseName", source = "outboundInfo.warehouseName")
    @Mapping(target = "totalAmount", source = "outboundInfo.totalAmount")
    @Mapping(target = "status", source = "outboundInfo.status")
    @Mapping(target = "remark", source = "outboundInfo.remark")
    @Mapping(target = "createTime", source = "createTime")
    OutboundOrderItemDTO outboundOrderToItemDTO(OutboundOrder outboundOrder);
}
