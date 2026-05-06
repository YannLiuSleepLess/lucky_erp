package com.erp.finance.domain.service.impl;

import com.erp.common.constant.TimeConstant;
import com.erp.common.utils.BusinessNoGenerator;
import com.erp.finance.constant.FinanceStatusConstant;
import com.erp.finance.domain.entity.AccountsPayable;
import com.erp.finance.domain.entity.valueObject.PayableInfo;
import com.erp.finance.domain.repository.AccountsPayableRepository;
import com.erp.finance.domain.service.AccountsPayableCalculationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 应付账款计算服务实现
 * <p>实现应付账款的生成、金额核算、状态更新等业务逻辑</p>
 *
 * @author ERP System
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
public class AccountsPayableCalculationServiceImpl implements AccountsPayableCalculationService {

    private final AccountsPayableRepository accountsPayableRepository;
    private final BusinessNoGenerator businessNoGenerator;

    @Override
    public AccountsPayable generateAccountsPayable(Long purchaseOrderId, String purchaseOrderNo, Long supplierId, String supplierName, BigDecimal totalAmount, Long tenantId) {
        // 生成应付账款编号
        String payableNo = businessNoGenerator.generateAccountsPayableNo();

        // 创建应付账款信息
        PayableInfo payableInfo = new PayableInfo();
        payableInfo.setPayableNo(payableNo);
        payableInfo.setPurchaseOrderId(purchaseOrderId);
        payableInfo.setPurchaseOrderNo(purchaseOrderNo);
        payableInfo.setSupplierId(supplierId);
        payableInfo.setSupplierName(supplierName);
        // 使用事件中的订单总金额
        payableInfo.setPayableAmount(totalAmount);
        payableInfo.setPaidAmount(BigDecimal.ZERO);
        payableInfo.setUnpaidAmount(totalAmount); // 未付金额 = 应付金额
        // 到期日期默认为当前日期后30天
        Date dueDate = new Date();
        dueDate.setTime(dueDate.getTime() + TimeConstant.MILLIS_30_DAYS);
        payableInfo.setDueDate(dueDate);
        // 状态默认为未结清
        payableInfo.setStatus(FinanceStatusConstant.STATUS_UNPAID);

        // 创建应付账款（不保存，由应用层统一保存）
        AccountsPayable accountsPayable = new AccountsPayable();
        accountsPayable.setTenantId(tenantId);
        accountsPayable.setPayableInfo(payableInfo);

        return accountsPayable;
    }

    @Override
    public void calculatePayableAmountAndDueDate(AccountsPayable accountsPayable) {
        // 这里应该根据采购订单的实际金额计算应付金额
        // 实际实现中，需要通过采购服务获取采购订单的金额信息
        // 这里暂时简单处理，保持当前金额不变

        // 重新计算未付金额
        PayableInfo payableInfo = accountsPayable.getPayableInfo();
        BigDecimal payableAmount = payableInfo.getPayableAmount();
        BigDecimal paidAmount = payableInfo.getPaidAmount();
        payableInfo.setUnpaidAmount(payableAmount.subtract(paidAmount));
    }

    @Override
    public void updatePayableStatus(AccountsPayable accountsPayable) {
        PayableInfo payableInfo = accountsPayable.getPayableInfo();
        BigDecimal unpaidAmount = payableInfo.getUnpaidAmount();

        if (unpaidAmount.compareTo(BigDecimal.ZERO) == 0) {
            // 全部已结清
            payableInfo.setStatus(FinanceStatusConstant.STATUS_PAID);
        } else if (unpaidAmount.compareTo(payableInfo.getPayableAmount()) < 0) {
            // 部分已结清
            payableInfo.setStatus(FinanceStatusConstant.STATUS_PARTIAL);
        } else {
            // 未结清
            payableInfo.setStatus(FinanceStatusConstant.STATUS_UNPAID);
        }

        // 更新应付账款
        accountsPayableRepository.update(accountsPayable);
    }

    @Override
    public void recalculatePayableAmount(AccountsPayable accountsPayable, BigDecimal actualTotalAmount) {
        PayableInfo payableInfo = accountsPayable.getPayableInfo();

        // 1. 获取已付款金额（保持已有付款记录不变）
        BigDecimal paidAmount = payableInfo.getPaidAmount();

        // 2. 更新应付金额为实际入库金额
        payableInfo.setPayableAmount(actualTotalAmount);

        // 3. 重新计算未付金额 = 应付金额 - 已付金额
        BigDecimal unpaidAmount = actualTotalAmount.subtract(paidAmount);
        payableInfo.setUnpaidAmount(unpaidAmount);

        // 4. 根据未付金额更新状态
        if (unpaidAmount.compareTo(BigDecimal.ZERO) == 0) {
            // 全部已结清
            payableInfo.setStatus(FinanceStatusConstant.STATUS_PAID);
        } else if (unpaidAmount.compareTo(actualTotalAmount) < 0) {
            // 部分已结清
            payableInfo.setStatus(FinanceStatusConstant.STATUS_PARTIAL);
        } else {
            // 未结清
            payableInfo.setStatus(FinanceStatusConstant.STATUS_UNPAID);
        }
    }
}