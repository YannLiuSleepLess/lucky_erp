package com.erp.finance.domain.service;

import com.erp.finance.domain.entity.AccountsReceivable;

import java.math.BigDecimal;

/**
 * 应收账款计算服务接口
 * <p>提供应收账款的生成、金额核算、状态更新等核心业务逻辑</p>
 *
 * @author ERP System
 * @since 1.0
 */
public interface AccountsReceivableCalculationService {
    /**
     * 根据销售订单生成应收账款
     *
     * @param saleOrderId 销售订单ID
     * @param tenantId    租户ID
     * @return 应收账款
     */
    AccountsReceivable generateAccountsReceivable(Long saleOrderId, Long tenantId);

    /**
     * 根据事件数据生成应收账款（包含冗余字段）
     * <p>由 SaleOrderApprovedEvent 事件触发，包含完整的订单信息</p>
     *
     * @param saleOrderId  销售订单ID
     * @param orderNo      销售订单编号（冗余，用于展示）
     * @param customerId   客户ID
     * @param customerName 客户名称（冗余，用于展示）
     * @param totalAmount  订单总金额（从MQ事件中获取）
     * @param tenantId     租户ID
     * @return 应收账款（未保存）
     */
    AccountsReceivable generateAccountsReceivableFromEvent(Long saleOrderId, String orderNo, Long customerId, String customerName, BigDecimal totalAmount, Long tenantId);

    /**
     * 核算应收账款金额和到期日期
     *
     * @param accountsReceivable 应收账款
     */
    void calculateReceivableAmountAndDueDate(AccountsReceivable accountsReceivable);

    /**
     * 更新应收账款状态
     *
     * @param accountsReceivable 应收账款
     */
    void updateReceivableStatus(AccountsReceivable accountsReceivable);

    /**
     * 根据实际出库金额重新计算应收账款
     * <p>当出库单确认后，根据实际出库数量调整应收金额</p>
     *
     * @param accountsReceivable 应收账款
     * @param actualTotalAmount  实际出库总金额
     */
    void recalculateReceivableAmount(AccountsReceivable accountsReceivable, BigDecimal actualTotalAmount);
}