package com.erp.finance.application.dto;

import lombok.Data;

import java.util.Date;

/**
 * 财务报表请求数据传输对象
 * <p>用于接收生成财务报表的请求参数</p>
 *
 * @author ERP System
 * @since 1.0
 */
@Data
public class FinancialReportRequestDTO {
    /**
     * 开始日期
     */
    private Date startDate;

    /**
     * 结束日期
     */
    private Date endDate;
}
