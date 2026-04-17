package com.erp.finance.domain.service.impl;

import com.erp.finance.constant.FinanceStatusConstant;
import com.erp.finance.domain.entity.AccountsReceivable;
import com.erp.finance.domain.entity.valueObject.ReceivableInfo;
import com.erp.finance.domain.repository.AccountsReceivableRepository;
import com.erp.finance.domain.service.AccountsReceivableCalculationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.UUID;

/**
 * 应收账款计算服务实现
 * <p>实现应收账款的生成、金额核算、状态更新等业务逻辑</p>
 *
 * @author ERP System
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
public class AccountsReceivableCalculationServiceImpl implements AccountsReceivableCalculationService {

    private final AccountsReceivableRepository accountsReceivableRepository;

    @Override
    public AccountsReceivable generateAccountsReceivable(Long saleOrderId, Long tenantId) {
        // 生成应收账款编号
        String receivableNo = "AR" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        // 创建应收账款信息
        ReceivableInfo receivableInfo = new ReceivableInfo();
        receivableInfo.setReceivableNo(receivableNo);
        receivableInfo.setSaleOrderId(saleOrderId);
        // 客户ID需要从销售订单中获取，这里暂时设为0，实际应该通过销售服务获取
        receivableInfo.setCustomerId(0L);
        // 应收金额需要从销售订单中获取，这里暂时设为0，实际应该通过销售服务获取
        receivableInfo.setReceivableAmount(BigDecimal.ZERO);
        receivableInfo.setCollectedAmount(BigDecimal.ZERO);
        receivableInfo.setUncollectedAmount(BigDecimal.ZERO);
        // 到期日期默认为当前日期后30天
        Date dueDate = new Date();
        dueDate.setTime(dueDate.getTime() + 30L * 24 * 60 * 60 * 1000);
        receivableInfo.setDueDate(dueDate);
        // 状态默认为未结清
        receivableInfo.setStatus(FinanceStatusConstant.STATUS_UNPAID);

        // 创建应收账款
        AccountsReceivable accountsReceivable = new AccountsReceivable();
        accountsReceivable.setTenantId(tenantId);
        accountsReceivable.setReceivableInfo(receivableInfo);

        // 保存应收账款
        return accountsReceivableRepository.save(accountsReceivable);
    }

    @Override
    public void calculateReceivableAmountAndDueDate(AccountsReceivable accountsReceivable) {
        // 这里应该根据销售订单的实际金额计算应收金额
        // 实际实现中，需要通过销售服务获取销售订单的金额信息
        // 这里暂时简单处理，保持当前金额不变

        // 重新计算未收金额
        ReceivableInfo receivableInfo = accountsReceivable.getReceivableInfo();
        BigDecimal receivableAmount = receivableInfo.getReceivableAmount();
        BigDecimal collectedAmount = receivableInfo.getCollectedAmount();
        receivableInfo.setUncollectedAmount(receivableAmount.subtract(collectedAmount));
    }

    @Override
    public void updateReceivableStatus(AccountsReceivable accountsReceivable) {
        ReceivableInfo receivableInfo = accountsReceivable.getReceivableInfo();
        BigDecimal uncollectedAmount = receivableInfo.getUncollectedAmount();

        if (uncollectedAmount.compareTo(BigDecimal.ZERO) == 0) {
            // 全部已结清
            receivableInfo.setStatus(FinanceStatusConstant.STATUS_PAID);
        } else if (uncollectedAmount.compareTo(receivableInfo.getReceivableAmount()) < 0) {
            // 部分已结清
            receivableInfo.setStatus(FinanceStatusConstant.STATUS_PARTIAL);
        } else {
            // 未结清
            receivableInfo.setStatus(FinanceStatusConstant.STATUS_UNPAID);
        }

        // 更新应收账款
        accountsReceivableRepository.update(accountsReceivable);
    }
}