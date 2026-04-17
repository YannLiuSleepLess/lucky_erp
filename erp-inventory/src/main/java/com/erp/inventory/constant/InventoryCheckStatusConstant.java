package com.erp.inventory.constant;

/**
 * 盘点单状态常量
 */
public final class InventoryCheckStatusConstant {

    private InventoryCheckStatusConstant() {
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
     * 状态：已取消
     */
    public static final int STATUS_CANCELLED = 3;
}
