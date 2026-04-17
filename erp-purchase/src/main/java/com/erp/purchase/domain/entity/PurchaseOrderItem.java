package com.erp.purchase.domain.entity;

import com.erp.purchase.domain.entity.valueobject.OrderItemInfo;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 采购订单明细实体
 * <p>表示采购订单中的一个明细项</p>
 *
 * @author ERP Team
 */
@Getter
@Setter
public class PurchaseOrderItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 采购订单ID
     */
    private Long purchaseOrderId;

    /**
     * 订单明细信息值对象
     */
    private OrderItemInfo orderItemInfo;

    /**
     * 默认构造方法
     */
    public PurchaseOrderItem() {
    }

    /**
     * 构造方法
     *
     * @param id              主键ID
     * @param purchaseOrderId 采购订单ID
     * @param orderItemInfo   订单明细信息
     */
    public PurchaseOrderItem(Long id, Long purchaseOrderId, OrderItemInfo orderItemInfo) {
        this.id = id;
        this.purchaseOrderId = purchaseOrderId;
        this.orderItemInfo = orderItemInfo;
    }

    /**
     * 更新明细信息
     *
     * @param newInfo 新的明细信息
     */
    public void updateItemInfo(OrderItemInfo newInfo) {
        this.orderItemInfo = newInfo;
    }
}
