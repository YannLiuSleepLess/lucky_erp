package com.erp.sale.application.assembler;

import com.erp.sale.application.dto.req.SaleOrderItemReqDTO;
import com.erp.sale.application.dto.req.SaleOrderReqDTO;
import com.erp.sale.application.dto.resp.SaleOrderItemRespDTO;
import com.erp.sale.application.dto.resp.SaleOrderRespDTO;
import com.erp.sale.domain.entity.SaleOrder;
import com.erp.sale.domain.entity.SaleOrderItem;
import com.erp.sale.domain.entity.valueobject.SaleOrderInfo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 销售订单对象转换器
 * <p>负责销售订单相关对象之间的转换，包括DTO、Entity之间的相互转换</p>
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
     * <p>同时计算订单总金额并构建值对象</p>
     *
     * @param reqDTO 销售订单请求DTO
     * @return 销售订单实体
     */
    @Mappings({
            @Mapping(target = "items", source = "items"),
            @Mapping(target = "orderInfo", expression = "java(mapToSaleOrderInfo(reqDTO))")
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
     * <p>同时计算小计金额（数量*单价）</p>
     *
     * @param itemReqDTO 订单项请求DTO
     * @return 订单项实体
     */
    @Mappings({
            @Mapping(target = "subtotal", expression = "java(itemReqDTO.getQuantity().multiply(itemReqDTO.getUnitPrice()))")
    })
    SaleOrderItem orderItemDTOToEntityConvert(SaleOrderItemReqDTO itemReqDTO);

    /**
     * 将订单项实体转换为响应DTO
     *
     * @param item 订单项实体
     * @return 订单项响应DTO
     */
    SaleOrderItemRespDTO orderItemToDTO(SaleOrderItem item);

    /**
     * 将请求DTO映射为SaleOrderInfo值对象
     *
     * @param reqDTO 销售订单请求DTO
     * @return SaleOrderInfo值对象
     */
    default SaleOrderInfo mapToSaleOrderInfo(SaleOrderReqDTO reqDTO) {
        if (reqDTO == null) {
            return null;
        }
        BigDecimal totalAmount = calculateTotalAmount(reqDTO.getItems());
        return new SaleOrderInfo(
                reqDTO.getOrderNo(),
                reqDTO.getSaleDate() != null ? reqDTO.getSaleDate() : LocalDateTime.now(),
                reqDTO.getCustomerId(),
                totalAmount,
                reqDTO.getStatus(),
                reqDTO.getRemark()
        );
    }

    /**
     * 计算订单总金额
     * <p>遍历所有订单项，累加各项的小计金额</p>
     *
     * @param items 订单项请求DTO列表
     * @return 订单总金额
     */
    default BigDecimal calculateTotalAmount(List<SaleOrderItemReqDTO> items) {
        if (items == null || items.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return items.stream()
                .map(item -> item.getQuantity().multiply(item.getUnitPrice()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}

