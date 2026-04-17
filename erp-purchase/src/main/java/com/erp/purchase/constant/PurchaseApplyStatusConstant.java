package com.erp.purchase.constant;

/**
 * 采购申请状态常量
 */
public final class PurchaseApplyStatusConstant {

    private PurchaseApplyStatusConstant() {
    }

    /**
     * 审核状态：待审核
     */
    public static final int AUDIT_STATUS_PENDING = 1;

    /**
     * 审核状态：已通过
     */
    public static final int AUDIT_STATUS_APPROVED = 2;

    /**
     * 审核状态：已拒绝
     */
    public static final int AUDIT_STATUS_REJECTED = 3;
}
