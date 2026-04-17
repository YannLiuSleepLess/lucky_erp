package com.erp.finance.domain.service;

import com.erp.finance.domain.entity.AccountsReceivable;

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
}