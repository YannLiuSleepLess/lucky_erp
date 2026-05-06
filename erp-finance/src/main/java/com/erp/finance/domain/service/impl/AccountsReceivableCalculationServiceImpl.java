package com.erp.finance.domain.service.impl;

import com.erp.common.constant.TimeConstant;
import com.erp.common.utils.BusinessNoGenerator;
import com.erp.finance.constant.FinanceStatusConstant;
import com.erp.finance.domain.entity.AccountsReceivable;
import com.erp.finance.domain.entity.valueObject.ReceivableInfo;
import com.erp.finance.domain.repository.AccountsReceivableRepository;
import com.erp.finance.domain.service.AccountsReceivableCalculationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;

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
    private final BusinessNoGenerator businessNoGenerator;

    @Override
    public AccountsReceivable generateAccountsReceivable(Long saleOrderId, Long tenantId) {
        // 生成应收账款编号
        String receivableNo = businessNoGenerator.generateAccountsReceivableNo();

        // 创建应收账款信息
        ReceivableInfo receivableInfo = new ReceivableInfo();
        receivableInfo.setReceivableNo(receivableNo);
        receivableInfo.setSaleOrderId(saleOrderId);
        // 客户ID需要从销售订单中获取，这里暂时设为0，实际应该通过销售服务获取
        receivableInfo.setCustomerId(0L);
        receivableInfo.setCustomerName(null);
        receivableInfo.setSaleOrderNo(null);
        // 应收金额需要从销售订单中获取，这里暂时设为0，实际应该通过销售服务获取
        receivableInfo.setReceivableAmount(BigDecimal.ZERO);
        receivableInfo.setCollectedAmount(BigDecimal.ZERO);
        receivableInfo.setUncollectedAmount(BigDecimal.ZERO);
        // 到期日期默认为当前日期后30天
        Date dueDate = new Date();
        dueDate.setTime(dueDate.getTime() + TimeConstant.MILLIS_30_DAYS);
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

    /**
     * 根据事件数据生成应收账款（包含冗余字段）
     *
     * @param saleOrderId  销售订单ID
     * @param orderNo      销售订单编号（冗余，用于展示）
     * @param customerId   客户ID
     * @param customerName 客户名称（冗余，用于展示）
     * @param totalAmount  订单总金额（从MQ事件中获取）
     * @param tenantId     租户ID
     * @return 应收账款（未保存）
     */
    @Override
    public AccountsReceivable generateAccountsReceivableFromEvent(Long saleOrderId, String orderNo, Long customerId, String customerName, BigDecimal totalAmount, Long tenantId) {
        // 生成应收账款编号
        String receivableNo = businessNoGenerator.generateAccountsReceivableNo();

        // 创建应收账款信息
        ReceivableInfo receivableInfo = new ReceivableInfo();
        receivableInfo.setReceivableNo(receivableNo);
        receivableInfo.setSaleOrderId(saleOrderId);
        receivableInfo.setSaleOrderNo(orderNo);
        receivableInfo.setCustomerId(customerId);
        receivableInfo.setCustomerName(customerName);
        // 使用MQ事件中传递的订单总金额
        receivableInfo.setReceivableAmount(totalAmount != null ? totalAmount : BigDecimal.ZERO);
        receivableInfo.setCollectedAmount(BigDecimal.ZERO);
        receivableInfo.setUncollectedAmount(totalAmount != null ? totalAmount : BigDecimal.ZERO);
        // 到期日期默认为当前日期后30天（后续可根据业务规则调整）
        Date dueDate = new Date();
        dueDate.setTime(dueDate.getTime() + TimeConstant.MILLIS_30_DAYS);
        receivableInfo.setDueDate(dueDate);
        // 状态默认为未结清
        receivableInfo.setStatus(FinanceStatusConstant.STATUS_UNPAID);

        // 创建应收账款（不保存，由应用层统一保存）
        AccountsReceivable accountsReceivable = new AccountsReceivable();
        accountsReceivable.setTenantId(tenantId);
        accountsReceivable.setReceivableInfo(receivableInfo);

        return accountsReceivable;
    }

    @Override
    public void calculateReceivableAmountAndDueDate(AccountsReceivable accountsReceivable) {
        // 重新计算未收金额 = 应收金额 - 已收金额
        if (accountsReceivable == null || accountsReceivable.getReceivableInfo() == null) {
            return;
        }

        ReceivableInfo receivableInfo = accountsReceivable.getReceivableInfo();
        BigDecimal receivableAmount = receivableInfo.getReceivableAmount();
        BigDecimal collectedAmount = receivableInfo.getCollectedAmount() != null
                ? receivableInfo.getCollectedAmount() : BigDecimal.ZERO;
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

    /**
     * 根据实际出库金额重新计算应收账款
     * <p>当出库单确认后，根据实际出库数量调整应收金额</p>
     *
     * @param accountsReceivable 应收账款
     * @param actualTotalAmount  实际出库总金额
     */
    @Override
    public void recalculateReceivableAmount(AccountsReceivable accountsReceivable, BigDecimal actualTotalAmount) {
        ReceivableInfo receivableInfo = accountsReceivable.getReceivableInfo();

        // 1. 获取已收款金额（保持已有收款记录不变）
        BigDecimal collectedAmount = receivableInfo.getCollectedAmount();

        // 2. 更新应收金额为实际出库金额
        receivableInfo.setReceivableAmount(actualTotalAmount);

        // 3. 重新计算未收金额 = 应收金额 - 已收金额
        BigDecimal uncollectedAmount = actualTotalAmount.subtract(collectedAmount);
        receivableInfo.setUncollectedAmount(uncollectedAmount);

        // 4. 根据未收金额更新状态
        if (uncollectedAmount.compareTo(BigDecimal.ZERO) == 0) {
            // 全部已结清
            receivableInfo.setStatus(FinanceStatusConstant.STATUS_PAID);
        } else if (uncollectedAmount.compareTo(actualTotalAmount) < 0) {
            // 部分已结清
            receivableInfo.setStatus(FinanceStatusConstant.STATUS_PARTIAL);
        } else {
            // 未结清
            receivableInfo.setStatus(FinanceStatusConstant.STATUS_UNPAID);
        }
    }
}