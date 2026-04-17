package com.erp.finance.interfaces.controller;

import com.erp.common.result.R;
import com.erp.finance.application.dto.BalanceSheetDTO;
import com.erp.finance.application.dto.CashFlowStatementDTO;
import com.erp.finance.application.dto.ProfitStatementDTO;
import com.erp.finance.application.service.FinancialReportAppService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


/**
 * 财务报表控制器
 * <p>提供资产负债表、利润表、现金流量表等财务报表生成的RESTful API接口</p>
 *
 * @author ERP System
 * @since 1.0
 */
@Tag(name = "财务报表", description = "资产负债表、利润表、现金流量表等财务报表生成接口")
@RestController
@RequestMapping("/report")
@RequiredArgsConstructor
public class FinancialReportController {

    private final FinancialReportAppService financialReportAppService;

    /**
     * 生成资产负债表
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 资产负债表数据
     */
    @Operation(summary = "生成资产负债表", description = "根据指定日期范围生成资产负债表")
    @GetMapping("/balance-sheet")
    public R<BalanceSheetDTO> generateBalanceSheet(
            @Parameter(description = "开始日期（格式：yyyy-MM-dd）", required = true) @RequestParam("startDate") String startDate,
            @Parameter(description = "结束日期（格式：yyyy-MM-dd）", required = true) @RequestParam("endDate") String endDate) {
        BalanceSheetDTO balanceSheet = financialReportAppService.generateBalanceSheet(startDate, endDate);
        return R.ok(balanceSheet);
    }

    /**
     * 生成利润表
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 利润表数据
     */
    @Operation(summary = "生成利润表", description = "根据指定日期范围生成利润表")
    @GetMapping("/profit-statement")
    public R<ProfitStatementDTO> generateProfitStatement(
            @Parameter(description = "开始日期（格式：yyyy-MM-dd）", required = true) @RequestParam("startDate") String startDate,
            @Parameter(description = "结束日期（格式：yyyy-MM-dd）", required = true) @RequestParam("endDate") String endDate) {
        ProfitStatementDTO profitStatement = financialReportAppService.generateProfitStatement(startDate, endDate);
        return R.ok(profitStatement);
    }

    /**
     * 生成现金流量表
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 现金流量表数据
     */
    @Operation(summary = "生成现金流量表", description = "根据指定日期范围生成现金流量表")
    @GetMapping("/cash-flow-statement")
    public R<CashFlowStatementDTO> generateCashFlowStatement(
            @Parameter(description = "开始日期（格式：yyyy-MM-dd）", required = true) @RequestParam("startDate") String startDate,
            @Parameter(description = "结束日期（格式：yyyy-MM-dd）", required = true) @RequestParam("endDate") String endDate) {
        CashFlowStatementDTO cashFlowStatement = financialReportAppService.generateCashFlowStatement(startDate, endDate);
        return R.ok(cashFlowStatement);
    }
}