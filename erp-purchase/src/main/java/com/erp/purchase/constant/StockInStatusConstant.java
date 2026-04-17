package com.erp.purchase.constant;

/**
 * 采购入库单状态常量
 * <p>定义采购入库单的各种状态值</p>
 *
 * @author ERP Team
 */
public final class StockInStatusConstant {

    private StockInStatusConstant() {
    }

    /**
     * 状态：待确认
     */
    public static final int STATUS_PENDING = 1;

    /**
     * 状态：已确认
     */
    public static final int STATUS_CONFIRMED = 2;

    /**
     * 状态：已完成
     */
    public static final int STATUS_COMPLETED = 3;

    /**
     * 状态：已取消
     */
    public static final int STATUS_CANCELLED = 4;
}
