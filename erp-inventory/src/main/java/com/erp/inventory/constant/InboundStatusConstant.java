package com.erp.inventory.constant;

/**
 * 入库单状态常量
 */
public final class InboundStatusConstant {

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

    private InboundStatusConstant() {
    }
}
