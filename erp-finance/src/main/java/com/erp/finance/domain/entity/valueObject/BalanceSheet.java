package com.erp.finance.domain.entity.valueObject;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 资产负债表值对象
 * <p>反映企业在特定日期的财务状况，包括资产、负债和所有者权益</p>
 *
 * @author ERP System
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BalanceSheet {
    /**
     * 资产总额
     */
    private BigDecimal totalAssets;

    /**
     * 负债总额
     */
    private BigDecimal totalLiabilities;

    /**
     * 所有者权益
     */
    private BigDecimal ownerEquity;

    /**
     * 验证资产负债表是否平衡
     * 资产 = 负债 + 所有者权益
     *
     * @return 是否平衡
     */
    public boolean isBalanced() {
        if (totalAssets == null || totalLiabilities == null || ownerEquity == null) {
            return false;
        }
        return totalAssets.compareTo(totalLiabilities.add(ownerEquity)) == 0;
    }
}
