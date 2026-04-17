package com.erp.finance.domain.entity.valueObject;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 利润表值对象
 * <p>反映企业在一定会计期间的经营成果，包括收入、成本、费用和利润</p>
 *
 * @author ERP System
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProfitStatement {
    /**
     * 营业收入
     */
    private BigDecimal revenue;

    /**
     * 营业成本
     */
    private BigDecimal costOfSales;

    /**
     * 毛利润
     */
    private BigDecimal grossProfit;

    /**
     * 营业费用
     */
    private BigDecimal operatingExpenses;

    /**
     * 营业利润
     */
    private BigDecimal operatingProfit;

    /**
     * 净利润
     */
    private BigDecimal netProfit;

    /**
     * 计算毛利率
     *
     * @return 毛利率（百分比）
     */
    public BigDecimal getGrossProfitMargin() {
        if (revenue == null || revenue.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return grossProfit.divide(revenue, 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"));
    }

    /**
     * 计算净利率
     *
     * @return 净利率（百分比）
     */
    public BigDecimal getNetProfitMargin() {
        if (revenue == null || revenue.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return netProfit.divide(revenue, 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"));
    }
}
