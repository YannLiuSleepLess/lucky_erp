package com.erp.finance.application.assembler;

import com.erp.finance.application.dto.BalanceSheetDTO;
import com.erp.finance.application.dto.CashFlowStatementDTO;
import com.erp.finance.application.dto.ProfitStatementDTO;
import com.erp.finance.domain.entity.valueObject.BalanceSheet;
import com.erp.finance.domain.entity.valueObject.CashFlowStatement;
import com.erp.finance.domain.entity.valueObject.ProfitStatement;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * 财务报表对象转换器
 * <p>负责财务报表值对象与DTO之间的相互转换，使用MapStruct实现高性能映射</p>
 *
 * @author ERP System
 * @since 1.0
 */
@Mapper
public interface FinancialReportAssembler {

    FinancialReportAssembler INSTANCE = Mappers.getMapper(FinancialReportAssembler.class);

    /**
     * 资产负债表值对象转 DTO
     */
    BalanceSheetDTO toDTO(BalanceSheet balanceSheet);

    /**
     * 利润表值对象转 DTO
     */
    ProfitStatementDTO toDTO(ProfitStatement profitStatement);

    /**
     * 现金流量表值对象转 DTO
     */
    CashFlowStatementDTO toDTO(CashFlowStatement cashFlowStatement);
}
