package com.erp.finance.domain.entity.valueObject;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 现金流量表值对象
 * <p>反映企业在一定会计期间现金和现金等价物的流入和流出情况</p>
 *
 * @author ERP System
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CashFlowStatement {
    /**
     * 经营活动现金流
     */
    private BigDecimal operatingCashFlow;

    /**
     * 投资活动现金流
     */
    private BigDecimal investingCashFlow;

    /**
     * 筹资活动现金流
     */
    private BigDecimal financingCashFlow;

    /**
     * 现金净流量
     */
    private BigDecimal netCashFlow;

    /**
     * 计算总现金流
     *
     * @return 总现金流（经营+投资+筹资）
     */
    public BigDecimal getTotalCashFlow() {
        BigDecimal total = BigDecimal.ZERO;
        if (operatingCashFlow != null) {
            total = total.add(operatingCashFlow);
        }
        if (investingCashFlow != null) {
            total = total.add(investingCashFlow);
        }
        if (financingCashFlow != null) {
            total = total.add(financingCashFlow);
        }
        return total;
    }

    /**
     * 验证现金流是否一致
     * 现金净流量 = 经营现金流 + 投资现金流 + 筹资现金流
     *
     * @return 是否一致
     */
    public boolean isConsistent() {
        BigDecimal calculated = getTotalCashFlow();
        if (netCashFlow == null) {
            return false;
        }
        return netCashFlow.compareTo(calculated) == 0;
    }
}
