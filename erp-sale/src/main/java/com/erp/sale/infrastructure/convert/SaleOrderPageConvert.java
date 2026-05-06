package com.erp.sale.infrastructure.convert;

import com.erp.sale.domain.dto.resp.SaleOrderItemDTO;
import com.erp.sale.domain.entity.SaleOrder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 销售订单分页查询对象转换器
 * <p>负责销售订单Entity到分页响应Item DTO的转换</p>
 *
 * @author ERP Team
 */
@Mapper
public interface SaleOrderPageConvert {
    /**
     * 获取单例实例
     */
    SaleOrderPageConvert INSTANCE = Mappers.getMapper(SaleOrderPageConvert.class);

    /**
     * 将销售订单实体转换为分页响应项DTO
     *
     * @param saleOrder 销售订单实体
     * @return 销售订单分页响应项DTO
     */
    @Mappings({
            @Mapping(target = "orderNo", source = "orderInfo.orderNo"),
            @Mapping(target = "saleDate", source = "orderInfo.saleDate"),
            @Mapping(target = "customerId", source = "orderInfo.customerId"),
            @Mapping(target = "customerName", source = "orderInfo.customerName"),
            @Mapping(target = "totalAmount", source = "orderInfo.totalAmount"),
            @Mapping(target = "status", source = "orderInfo.status"),
            @Mapping(target = "remark", source = "orderInfo.remark")
    })
    SaleOrderItemDTO saleOrderToItemDTO(SaleOrder saleOrder);

    /**
     * 将销售订单实体列表转换为分页响应项DTO列表
     *
     * @param saleOrders 销售订单实体列表
     * @return 销售订单分页响应项DTO列表
     */
    List<SaleOrderItemDTO> saleOrderListToItemDTOList(List<SaleOrder> saleOrders);
}
