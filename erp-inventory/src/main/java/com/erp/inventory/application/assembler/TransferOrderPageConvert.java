package com.erp.inventory.application.assembler;

import com.erp.inventory.domain.dto.resp.TransferOrderItemDTO;
import com.erp.inventory.domain.entity.TransferOrder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 调拨单分页响应转换器
 * 用于将TransferOrder领域实体转换为分页响应ItemDTO
 *
 * @author ERP Team
 */
@Mapper
public interface TransferOrderPageConvert {
    TransferOrderPageConvert INSTANCE = Mappers.getMapper(TransferOrderPageConvert.class);

    /**
     * 将TransferOrder实体列表转换为分页响应项DTO列表
     *
     * @param transferOrders 调拨单实体列表
     * @return 调拨单分页响应项DTO列表
     */
    List<TransferOrderItemDTO> transferOrderListToItemDTOList(List<TransferOrder> transferOrders);

    /**
     * 将单个TransferOrder实体转换为分页响应项DTO
     *
     * @param transferOrder 调拨单实体
     * @return 调拨单分页响应项DTO
     */
    @Mapping(target = "transferNo", source = "transferInfo.transferNo")
    @Mapping(target = "transferDate", source = "transferInfo.transferDate")
    @Mapping(target = "sourceWarehouseId", source = "transferInfo.sourceWarehouseId")
    @Mapping(target = "sourceWarehouseName", source = "transferInfo.sourceWarehouseName")
    @Mapping(target = "targetWarehouseId", source = "transferInfo.targetWarehouseId")
    @Mapping(target = "targetWarehouseName", source = "transferInfo.targetWarehouseName")
    @Mapping(target = "status", source = "transferInfo.status")
    @Mapping(target = "remark", source = "transferInfo.remark")
    TransferOrderItemDTO transferOrderToItemDTO(TransferOrder transferOrder);
}
