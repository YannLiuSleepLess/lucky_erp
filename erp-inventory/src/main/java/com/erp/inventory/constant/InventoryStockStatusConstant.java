package com.erp.inventory.constant;

/**
 * 库存状态常量
 */
public final class InventoryStockStatusConstant {

    private InventoryStockStatusConstant() {
    }

    /**
     * 库存状态：正常
     */
    public static final int STOCK_STATUS_NORMAL = 1;

    /**
     * 库存状态：低于安全库存
     */
    public static final int STOCK_STATUS_LOW = 2;

    /**
     * 库存状态：高于预警库存
     */
    public static final int STOCK_STATUS_HIGH = 3;
}
