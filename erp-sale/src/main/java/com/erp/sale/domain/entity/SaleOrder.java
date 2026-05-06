package com.erp.sale.domain.entity;

import com.erp.sale.constant.SaleOrderStatusConstant;
import com.erp.sale.domain.entity.valueobject.SaleOrderInfo;
import lombok.Data;

import java.util.List;

/**
 * 销售订单实体
 * <p>表示销售业务中的订单聚合根，包含订单基本信息和订单项列表</p>
 *
 * @author ERP Team
 */
@Data
public class SaleOrder {
    /**
     * 订单ID
     */
    private Long id;

    /**
     * 租户ID
     */
    private Long tenantId;

    /**
     * 订单信息值对象
     */
    private SaleOrderInfo orderInfo;

    /**
     * 订单项列表
     */
    private List<SaleOrderItem> items;

    /**
     * 完成订单
     * <p>将订单状态更新为已完成</p>
     */
    public void complete() {
        if (orderInfo != null) {
            this.orderInfo = new SaleOrderInfo(
                    orderInfo.getOrderNo(),
                    orderInfo.getSaleDate(),
                    orderInfo.getCustomerId(),
                    orderInfo.getCustomerName(),
                    orderInfo.getTotalAmount(),
                    SaleOrderStatusConstant.STATUS_COMPLETED,
                    orderInfo.getRemark()
            );
        }
    }
}
