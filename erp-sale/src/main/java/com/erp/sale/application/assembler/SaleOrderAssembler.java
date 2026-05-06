package com.erp.sale.application.assembler;

import com.erp.sale.domain.dto.req.SaleOrderItemReqDTO;
import com.erp.sale.domain.dto.req.SaleOrderReqDTO;
import com.erp.sale.domain.dto.resp.SaleOrderItemRespDTO;
import com.erp.sale.domain.dto.resp.SaleOrderRespDTO;
import com.erp.sale.domain.entity.SaleOrder;
import com.erp.sale.domain.entity.SaleOrderItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 销售订单对象转换器
 * <p>负责销售订单相关对象之间的转换，包括DTO、Entity之间的相互转换</p>
 * <p>注意：本转换器仅做数据映射，不包含业务逻辑（如金额计算、状态设置等）</p>
 *
 * @author ERP Team
 */
@Mapper
public interface SaleOrderAssembler {
    /**
     * 获取单例实例
     */
    SaleOrderAssembler INSTANCE = Mappers.getMapper(SaleOrderAssembler.class);

    /**
     * 将销售订单请求DTO转换为实体对象
     * <p>仅做数据映射，不计算总金额、不设置状态</p>
     *
     * @param reqDTO 销售订单请求DTO
     * @return 销售订单实体
     */
    @Mappings({
            @Mapping(target = "items", source = "items"),
            @Mapping(target = "orderInfo.orderNo", source = "orderNo"),
            @Mapping(target = "orderInfo.saleDate", source = "saleDate"),
            @Mapping(target = "orderInfo.customerId", source = "customerId"),
            @Mapping(target = "orderInfo.customerName", source = "customerName"),
            @Mapping(target = "orderInfo.totalAmount", ignore = true),
            @Mapping(target = "orderInfo.status", ignore = true),
            @Mapping(target = "orderInfo.remark", source = "remark")
    })
    SaleOrder orderDTOToEntityConvert(SaleOrderReqDTO reqDTO);

    /**
     * 将销售订单实体转换为响应DTO
     *
     * @param saleOrder 销售订单实体
     * @return 销售订单响应DTO
     */
    @Mappings({
            @Mapping(target = "orderNo", source = "orderInfo.orderNo"),
            @Mapping(target = "saleDate", source = "orderInfo.saleDate"),
            @Mapping(target = "customerId", source = "orderInfo.customerId"),
            @Mapping(target = "customerName", source = "orderInfo.customerName"),
            @Mapping(target = "totalAmount", source = "orderInfo.totalAmount"),
            @Mapping(target = "status", source = "orderInfo.status"),
            @Mapping(target = "remark", source = "orderInfo.remark"),
            @Mapping(target = "items", source = "items")
    })
    SaleOrderRespDTO orderToDTO(SaleOrder saleOrder);

    /**
     * 将销售订单实体列表转换为响应DTO列表
     *
     * @param saleOrders 销售订单实体列表
     * @return 销售订单响应DTO列表
     */
    List<SaleOrderRespDTO> ordersToDTOs(List<SaleOrder> saleOrders);

    /**
     * 将订单项请求DTO转换为实体对象
     * <p>仅做数据映射，不计算小计金额</p>
     *
     * @param itemReqDTO 订单项请求DTO
     * @return 订单项实体
     */
    SaleOrderItem orderItemDTOToEntityConvert(SaleOrderItemReqDTO itemReqDTO);

    /**
     * 将订单项实体转换为响应DTO
     *
     * @param item 订单项实体
     * @return 订单项响应DTO
     */
    SaleOrderItemRespDTO orderItemToDTO(SaleOrderItem item);


}

