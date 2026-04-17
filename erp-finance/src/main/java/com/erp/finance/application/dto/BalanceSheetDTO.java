package com.erp.finance.application.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 资产负债表数据传输对象
 * <p>用于在表现层和应用层之间传输资产负债表相关数据</p>
 *
 * @author ERP System
 * @since 1.0
 */
@Data
public class BalanceSheetDTO {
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
}
