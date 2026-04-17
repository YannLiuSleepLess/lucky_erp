package com.erp.inventory.constant;

/**
 * 出库单状态常量
 */
public final class OutboundStatusConstant {

    private OutboundStatusConstant() {
    }

    /**
     * 状态：待出库
     */
    public static final int STATUS_PENDING = 1;

    /**
     * 状态：部分出库
     */
    public static final int STATUS_PARTIAL = 2;

    /**
     * 状态：已完成
     */
    public static final int STATUS_COMPLETED = 3;

    /**
     * 状态：已取消
     */
    public static final int STATUS_CANCELLED = 4;
}
