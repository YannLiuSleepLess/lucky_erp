package com.erp.finance.domain.dto.resp;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 应收账款统计响应DTO
 * <p>用于返回应收账款的统计数据，包含应收总额、已收总额、未收总额等关键指标</p>
 *
 * @author ERP System
 * @since 1.0
 */
@Data
public class AccountsReceivableStatisticsDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 应收总额（所有应收账款的总和）
     */
    private BigDecimal totalReceivableAmount;

    /**
     * 本月新增应收总额（本月创建的应收账款总和）
     */
    private BigDecimal monthlyNewReceivableAmount;

    /**
     * 已收总额（所有已收款金额的总和）
     */
    private BigDecimal totalCollectedAmount;

    /**
     * 本月收款总额（本月收款记录的金额总和）
     */
    private BigDecimal monthlyCollectedAmount;

    /**
     * 未收总额（所有未收款金额的总和）
     */
    private BigDecimal totalUncollectedAmount;

    /**
     * 未收占比（未收总额 / 应收总额 * 100%）
     */
    private BigDecimal uncollectedRatio;

    /**
     * 逾期总额（到期日期已过且未完全收款的金额总和）
     */
    private BigDecimal overdueAmount;
}
