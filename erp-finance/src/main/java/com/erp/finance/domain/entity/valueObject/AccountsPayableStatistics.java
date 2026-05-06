package com.erp.finance.domain.entity.valueObject;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 应付账款统计结果值对象
 * <p>封装应付账款的各项统计指标，作为领域层的数据载体</p>
 *
 * @author ERP System
 * @since 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountsPayableStatistics implements Serializable {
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
