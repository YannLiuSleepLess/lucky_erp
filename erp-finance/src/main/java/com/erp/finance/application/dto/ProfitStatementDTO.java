package com.erp.finance.application.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 利润表数据传输对象
 * <p>用于在表现层和应用层之间传输利润表相关数据</p>
 *
 * @author ERP System
 * @since 1.0
 */
@Data
public class ProfitStatementDTO {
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
}
