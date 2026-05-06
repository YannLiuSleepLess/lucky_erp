package com.erp.purchase.constant;

/**
 * 采购申请执行状态常量
 * <p>定义采购申请的执行状态，用于跟踪申请拆单后的订单处理进度</p>
 *
 * @author ERP Team
 */
public final class PurchaseApplyExecutionStatusConstant {

    /**
     * 执行状态：未开始
     * <p>申请审核通过，但还没有任何订单被审核</p>
     */
    public static final int NOT_STARTED = 1;

    /**
     * 执行状态：处理中
     * <p>有订单已审核通过，但还有订单处于草稿状态</p>
     */
    public static final int IN_PROGRESS = 2;

    /**
     * 执行状态：全部完成
     * <p>所有订单都已审核通过或已完成</p>
     */
    public static final int ALL_COMPLETED = 3;

    /**
     * 执行状态：部分拒绝
     * <p>有订单审核通过，但有订单被拒绝</p>
     */
    public static final int PARTIAL_REJECTED = 4;

    /**
     * 执行状态：全部拒绝
     * <p>所有订单都被拒绝</p>
     */
    public static final int ALL_REJECTED = 5;

    private PurchaseApplyExecutionStatusConstant() {
    }
}
