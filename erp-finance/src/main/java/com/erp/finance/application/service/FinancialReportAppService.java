package com.erp.finance.application.service;

import com.erp.common.tenant.TenantContextHolder;
import com.erp.finance.application.assembler.FinancialReportAssembler;
import com.erp.finance.application.dto.BalanceSheetDTO;
import com.erp.finance.application.dto.CashFlowStatementDTO;
import com.erp.finance.application.dto.ProfitStatementDTO;
import com.erp.finance.domain.service.FinancialReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 财务报表应用服务
 * <p>提供资产负债表、利润表、现金流量表等财务报表的生成操作</p>
 */
@Service
@RequiredArgsConstructor
public class FinancialReportAppService {

    private final FinancialReportService financialReportService;
    private final FinancialReportAssembler assembler = FinancialReportAssembler.INSTANCE;

    /**
     * 生成资产负债表
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 资产负债表数据
     */
    public BalanceSheetDTO generateBalanceSheet(String startDate, String endDate) {
        Long tenantId = TenantContextHolder.getTenantId();
        return assembler.toDTO(financialReportService.generateBalanceSheet(startDate, endDate, tenantId));
    }

    /**
     * 生成利润表
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 利润表数据
     */
    public ProfitStatementDTO generateProfitStatement(String startDate, String endDate) {
        Long tenantId = TenantContextHolder.getTenantId();
        return assembler.toDTO(financialReportService.generateProfitStatement(startDate, endDate, tenantId));
    }

    /**
     * 生成现金流量表
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 现金流量表数据
     */
    public CashFlowStatementDTO generateCashFlowStatement(String startDate, String endDate) {
        Long tenantId = TenantContextHolder.getTenantId();
        return assembler.toDTO(financialReportService.generateCashFlowStatement(startDate, endDate, tenantId));
    }
}