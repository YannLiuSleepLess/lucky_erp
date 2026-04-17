package com.erp.sale.constant;

/**
 * 销售订单状态常量
 */
public final class SaleOrderStatusConstant {

    private SaleOrderStatusConstant() {
    }

    /**
     * 状态：待审核
     */
    public static final int STATUS_PENDING = 1;

    /**
     * 状态：已审核
     */
    public static final int STATUS_AUDITED = 2;

    /**
     * 状态：已完成
     */
    public static final int STATUS_COMPLETED = 3;

    /**
     * 状态：已取消
     */
    public static final int STATUS_CANCELLED = 4;
}
