package com.erp.purchase.constant;

/**
 * 采购入库单状态常量
 * <p>定义采购入库单的各种状态值</p>
 *
 * @author ERP Team
 */
public final class StockInStatusConstant {

    /**
     * 状态：待入库
     */
    public static final int STATUS_PENDING = 1;
    /**
     * 状态：已完成
     */
    public static final int STATUS_COMPLETED = 2;
    /**
     * 状态：已取消
     */
    public static final int STATUS_CANCELLED = 3;

    private StockInStatusConstant() {
    }
}
