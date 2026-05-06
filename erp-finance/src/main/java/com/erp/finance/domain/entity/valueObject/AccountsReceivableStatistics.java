package com.erp.finance.domain.entity.valueObject;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 应收账款统计结果值对象
 * <p>封装应收账款的各项统计指标，作为领域层的数据载体</p>
 *
 * @author ERP System
 * @since 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountsReceivableStatistics implements Serializable {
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
