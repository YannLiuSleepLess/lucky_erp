package com.erp.finance.domain.service;

import com.erp.finance.domain.entity.AccountsPayable;

import java.math.BigDecimal;

/**
 * 应付账款计算服务接口
 * <p>提供应付账款的生成、金额核算、状态更新等核心业务逻辑</p>
 *
 * @author ERP System
 * @since 1.0
 */
public interface AccountsPayableCalculationService {
    /**
     * 根据采购订单生成应付账款
     *
     * @param purchaseOrderId 采购订单ID
     * @param purchaseOrderNo 采购订单编号
     * @param supplierId      供应商ID
     * @param supplierName    供应商名称
     * @param totalAmount     订单总金额
     * @param tenantId        租户ID
     * @return 应付账款
     */
    AccountsPayable generateAccountsPayable(Long purchaseOrderId, String purchaseOrderNo, Long supplierId, String supplierName, BigDecimal totalAmount, Long tenantId);

    /**
     * 核算应付账款金额和到期日期
     *
     * @param accountsPayable 应付账款
     */
    void calculatePayableAmountAndDueDate(AccountsPayable accountsPayable);

    /**
     * 更新应付账款状态
     *
     * @param accountsPayable 应付账款
     */
    void updatePayableStatus(AccountsPayable accountsPayable);

    /**
     * 根据实际入库金额重新计算应付账款
     * <p>当入库单确认后，根据实际入库数量调整应付金额</p>
     *
     * @param accountsPayable   应付账款
     * @param actualTotalAmount 实际入库总金额
     */
    void recalculatePayableAmount(AccountsPayable accountsPayable, BigDecimal actualTotalAmount);
}