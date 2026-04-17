package com.erp.finance.domain.service;

import com.erp.finance.domain.entity.valueObject.BalanceSheet;
import com.erp.finance.domain.entity.valueObject.CashFlowStatement;
import com.erp.finance.domain.entity.valueObject.ProfitStatement;

/**
 * 财务报表服务接口
 * <p>提供资产负债表、利润表、现金流量表等财务报表的生成逻辑</p>
 *
 * @author ERP System
 * @since 1.0
 */
public interface FinancialReportService {
    /**
     * 生成资产负债表
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @param tenantId  租户ID
     * @return 资产负债表
     */
    BalanceSheet generateBalanceSheet(String startDate, String endDate, Long tenantId);

    /**
     * 生成利润表
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @param tenantId  租户ID
     * @return 利润表
     */
    ProfitStatement generateProfitStatement(String startDate, String endDate, Long tenantId);

    /**
     * 生成现金流量表
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @param tenantId  租户ID
     * @return 现金流量表
     */
    CashFlowStatement generateCashFlowStatement(String startDate, String endDate, Long tenantId);
}