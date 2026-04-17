package com.erp.finance.application.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 现金流量表数据传输对象
 * <p>用于在表现层和应用层之间传输现金流量表相关数据</p>
 *
 * @author ERP System
 * @since 1.0
 */
@Data
public class CashFlowStatementDTO {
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
}
