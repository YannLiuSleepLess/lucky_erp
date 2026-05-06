package com.erp.finance.domain.dto.resp;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 应付账款统计响应DTO
 * <p>用于返回应付账款统计数据，包含7个字段</p>
 *
 * @author ERP System
 * @since 1.0
 */
@Data
@Schema(description = "应付账款统计响应")
public class AccountsPayableStatisticsDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "应付总额")
    private BigDecimal totalPayableAmount;

    @Schema(description = "本月新增应付总额")
    private BigDecimal monthlyNewPayableAmount;

    @Schema(description = "已付总额")
    private BigDecimal totalPaidAmount;

    @Schema(description = "本月付款总额")
    private BigDecimal monthlyPaymentAmount;

    @Schema(description = "未付总额")
    private BigDecimal totalUnpaidAmount;

    @Schema(description = "未付占比（%）")
    private BigDecimal unpaidRatio;

    @Schema(description = "逾期总额")
    private BigDecimal overdueAmount;
}
