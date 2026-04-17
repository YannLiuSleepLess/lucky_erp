package com.erp.finance.constant;

/**
 * 财务状态常量类
 * <p>定义应收/应付账款的状态常量，包括未结清、部分结清、已结清等状态</p>
 *
 * @author ERP System
 * @since 1.0
 */
public final class FinanceStatusConstant {

    private FinanceStatusConstant() {
    }

    /**
     * 应收/应付状态：未结清
     */
    public static final int STATUS_UNPAID = 1;

    /**
     * 应收/应付状态：部分结清
     */
    public static final int STATUS_PARTIAL = 2;

    /**
     * 应收/应付状态：已结清
     */
    public static final int STATUS_PAID = 3;
}
