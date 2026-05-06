package com.erp.finance.infrastructure.po;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 应收账款统计结果PO
 * <p>用于接收SQL聚合查询的统计结果</p>
 *
 * @author ERP System
 * @since 1.0
 */
@Data
public class AccountsReceivableStatisticsPO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 应收总额
     */
    private BigDecimal totalReceivableAmount;

    /**
     * 本月新增应收总额
     */
    private BigDecimal monthlyNewReceivableAmount;

    /**
     * 已收总额
     */
    private BigDecimal totalCollectedAmount;

    /**
     * 未收总额
     */
    private BigDecimal totalUncollectedAmount;

    /**
     * 逾期总额
     */
    private BigDecimal overdueAmount;
}
