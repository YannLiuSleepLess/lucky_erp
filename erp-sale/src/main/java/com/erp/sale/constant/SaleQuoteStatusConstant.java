package com.erp.sale.constant;

/**
 * 销售报价单状态常量
 */
public final class SaleQuoteStatusConstant {

    private SaleQuoteStatusConstant() {
    }

    /**
     * 状态：草稿
     */
    public static final int STATUS_DRAFT = 1;

    /**
     * 状态：已确认
     */
    public static final int STATUS_CONFIRMED = 2;

    /**
     * 状态：已过期
     */
    public static final int STATUS_EXPIRED = 3;

    /**
     * 状态：已取消
     */
    public static final int STATUS_CANCELLED = 4;
}
