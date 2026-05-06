package com.erp.sale.constant;

/**
 * 销售出库单状态常量
 *
 * @author ERP Team
 */
public final class StockOutStatusConstant {

    /**
     * 状态：待出库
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

    private StockOutStatusConstant() {
    }
}
