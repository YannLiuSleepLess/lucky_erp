package com.erp.finance.infrastructure.po;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 应付账款统计结果PO
 * <p>用于接收SQL聚合查询的统计结果</p>
 *
 * @author ERP System
 * @since 1.0
 */
@Data
public class AccountsPayableStatisticsPO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 应付总额
     */
    private BigDecimal totalPayableAmount;

    /**
     * 本月新增应付总额
     */
    private BigDecimal monthlyNewPayableAmount;

    /**
     * 已付总额
     */
    private BigDecimal totalPaidAmount;

    /**
     * 未付总额
     */
    private BigDecimal totalUnpaidAmount;

    /**
     * 逾期总额
     */
    private BigDecimal overdueAmount;
}
