package com.erp.purchase.domain.entity;

import com.erp.purchase.constant.PurchaseOrderStatusConstant;
import com.erp.purchase.domain.entity.valueobject.OrderInfo;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 采购订单聚合根
 * <p>表示一个采购订单，包含订单信息和订单明细列表</p>
 *
 * @author ERP Team
 */
@Getter
@Setter
public class PurchaseOrder implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 租户ID
     */
    private Long tenantId;

    /**
     * 订单信息值对象
     */
    private OrderInfo orderInfo;

    /**
     * 订单明细列表
     */
    private List<PurchaseOrderItem> items = new ArrayList<>();

    /**
     * 默认构造方法
     */
    public PurchaseOrder() {
    }

    /**
     * 构造方法
     *
     * @param id        主键ID
     * @param tenantId  租户ID
     * @param orderInfo 订单信息
     */
    public PurchaseOrder(Long id, Long tenantId, OrderInfo orderInfo) {
        this.id = id;
        this.tenantId = tenantId;
        this.orderInfo = orderInfo;
    }

    /**
     * 添加订单明细
     *
     * @param item 订单明细
     */
    public void addItem(PurchaseOrderItem item) {
        this.items.add(item);
    }

    /**
     * 审核通过
     * <p>将订单状态更新为已审核</p>
     */
    public void audit() {
        if (orderInfo != null) {
            this.orderInfo = new OrderInfo(
                    orderInfo.getOrderNo(),
                    orderInfo.getPurchaseDate(),
                    orderInfo.getSupplierId(),
                    orderInfo.getSupplierName(),
                    PurchaseOrderStatusConstant.STATUS_AUDITED,
                    orderInfo.getTotalAmount(),
                    orderInfo.getRemark(),
                    orderInfo.getSourceApplyId()
            );
        }
    }

    /**
     * 拒绝订单
     * <p>将订单状态更新为已拒绝</p>
     */
    public void reject() {
        if (orderInfo != null) {
            this.orderInfo = new OrderInfo(
                    orderInfo.getOrderNo(),
                    orderInfo.getPurchaseDate(),
                    orderInfo.getSupplierId(),
                    orderInfo.getSupplierName(),
                    PurchaseOrderStatusConstant.STATUS_REJECTED,
                    orderInfo.getTotalAmount(),
                    orderInfo.getRemark(),
                    orderInfo.getSourceApplyId()
            );
        }
    }

    /**
     * 完成订单
     * <p>将订单状态更新为已完成</p>
     */
    public void complete() {
        if (orderInfo != null) {
            this.orderInfo = new OrderInfo(
                    orderInfo.getOrderNo(),
                    orderInfo.getPurchaseDate(),
                    orderInfo.getSupplierId(),
                    orderInfo.getSupplierName(),
                    PurchaseOrderStatusConstant.STATUS_COMPLETED,
                    orderInfo.getTotalAmount(),
                    orderInfo.getRemark(),
                    orderInfo.getSourceApplyId()
            );
        }
    }

    /**
     * 更新订单信息
     *
     * @param newInfo 新的订单信息
     */
    public void updateOrderInfo(OrderInfo newInfo) {
        this.orderInfo = newInfo;
    }
}
