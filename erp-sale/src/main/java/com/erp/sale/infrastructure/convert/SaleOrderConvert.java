package com.erp.sale.infrastructure.convert;

import com.erp.sale.domain.entity.SaleOrder;
import com.erp.sale.domain.entity.SaleOrderItem;
import com.erp.sale.domain.entity.valueobject.SaleOrderInfo;
import com.erp.sale.infrastructure.po.SaleOrderItemPO;
import com.erp.sale.infrastructure.po.SaleOrderPO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 销售订单对象转换器（基础设施层）
 * <p>负责销售订单Entity与PO之间的转换，用于持久化层数据映射</p>
 *
 * @author ERP Team
 */
@Mapper
public interface SaleOrderConvert {
    /**
     * 获取单例实例
     */
    SaleOrderConvert INSTANCE = Mappers.getMapper(SaleOrderConvert.class);

    /**
     * 将销售订单PO转换为实体对象（不包含明细项）
     *
     * @param saleOrderPO 销售订单PO
     * @return 销售订单实体
     */
    @Mappings({
            @Mapping(target = "items", ignore = true),
            @Mapping(target = "orderInfo.orderNo", source = "orderNo"),
            @Mapping(target = "orderInfo.saleDate", source = "saleDate"),
            @Mapping(target = "orderInfo.customerId", source = "customerId"),
            @Mapping(target = "orderInfo.customerName", source = "customerName"),
            @Mapping(target = "orderInfo.totalAmount", source = "totalAmount"),
            @Mapping(target = "orderInfo.status", source = "status"),
            @Mapping(target = "orderInfo.remark", source = "remark")
    })
    SaleOrder saleOrderPOToEntity(SaleOrderPO saleOrderPO);

    /**
     * 将销售订单PO和明细项PO列表转换为实体对象（包含明细项）
     *
     * @param saleOrderPO      销售订单PO
     * @param saleOrderItemPOs 订单项PO列表
     * @return 销售订单实体
     */
    default SaleOrder saleOrderPOToEntity(SaleOrderPO saleOrderPO, List<SaleOrderItemPO> saleOrderItemPOs) {
        SaleOrder saleOrder = saleOrderPOToEntity(saleOrderPO);
        if (saleOrderItemPOs != null && !saleOrderItemPOs.isEmpty()) {
            saleOrder.setItems(saleOrderItemPOsToEntities(saleOrderItemPOs));
        }
        return saleOrder;
    }

    /**
     * 将销售订单实体转换为PO
     *
     * @param saleOrder 销售订单实体
     * @return 销售订单PO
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
    SaleOrderPO saleOrderToPO(SaleOrder saleOrder);

    /**
     * 将订单项实体列表转换为PO列表
     * <p>同时设置订单项的外键（销售订单ID）</p>
     *
     * @param items 订单项实体列表
     * @return 订单项PO列表
     */
    @Mappings({
            @Mapping(target = "saleOrderId", source = "saleOrder.id")
    })
    List<SaleOrderItemPO> saleOrderItemsToPOs(List<SaleOrderItem> items);

    /**
     * 将销售订单实体中的订单项转换为PO列表
     *
     * @param saleOrder 销售订单实体
     * @return 订单项PO列表
     */
    default List<SaleOrderItemPO> saleOrderItemsToPOs(SaleOrder saleOrder) {
        if (saleOrder == null || saleOrder.getItems() == null) {
            return null;
        }
        return saleOrderItemsToPOs(saleOrder.getItems());
    }

    /**
     * 将订单项PO转换为实体对象
     *
     * @param saleOrderItemPO 订单项PO
     * @return 订单项实体
     */
    SaleOrderItem saleOrderItemPOToEntity(SaleOrderItemPO saleOrderItemPO);

    /**
     * 将订单项PO列表转换为实体列表
     *
     * @param saleOrderItemPOs 订单项PO列表
     * @return 订单项实体列表
     */
    List<SaleOrderItem> saleOrderItemPOsToEntities(List<SaleOrderItemPO> saleOrderItemPOs);

    /**
     * 将订单项实体转换为PO
     *
     * @param saleOrderItem 订单项实体
     * @return 订单项PO
     */
    SaleOrderItemPO saleOrderItemToPO(SaleOrderItem saleOrderItem);

    /**
     * 将PO映射为SaleOrderInfo值对象
     *
     * @param saleOrderPO 销售订单PO
     * @return SaleOrderInfo值对象
     */
    default SaleOrderInfo mapToSaleOrderInfo(SaleOrderPO saleOrderPO) {
        if (saleOrderPO == null) {
            return null;
        }
        return new SaleOrderInfo(
                saleOrderPO.getOrderNo(),
                saleOrderPO.getSaleDate(),
                saleOrderPO.getCustomerId(),
                saleOrderPO.getCustomerName(),
                saleOrderPO.getTotalAmount(),
                saleOrderPO.getStatus(),
                saleOrderPO.getRemark()
        );
    }
}

