package com.erp.inventory.constant;

/**
 * 调拨单状态常量
 */
public final class TransferStatusConstant {

    /**
     * 状态：待确认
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

    private TransferStatusConstant() {
    }
}
