package com.erp.sale.constant;

/**
 * 销售报价单状态常量
 *
 * @author ERP Team
 */
public final class SaleQuoteStatusConstant {

    /**
     * 状态：草稿
     */
    public static final int STATUS_DRAFT = 0;
    /**
     * 状态：已转订单
     */
    public static final int STATUS_CONVERTED = 1;
    /**
     * 状态：已取消
     */
    public static final int STATUS_CANCELLED = 2;

    private SaleQuoteStatusConstant() {
    }
}
