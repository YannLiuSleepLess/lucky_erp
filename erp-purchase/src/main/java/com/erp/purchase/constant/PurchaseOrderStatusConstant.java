package com.erp.purchase.constant;

/**
 * 采购订单状态常量
 * <p>定义采购订单的各种状态值</p>
 *
 * @author ERP Team
 */
public final class PurchaseOrderStatusConstant {

    private PurchaseOrderStatusConstant() {
    }

    /**
     * 状态：草稿
     */
    public static final int STATUS_DRAFT = 1;

    /**
     * 状态：已审核
     */
    public static final int STATUS_AUDITED = 2;

    /**
     * 状态：已拒绝
     */
    public static final int STATUS_REJECTED = 3;

    /**
     * 状态：已完成
     */
    public static final int STATUS_COMPLETED = 4;
}
