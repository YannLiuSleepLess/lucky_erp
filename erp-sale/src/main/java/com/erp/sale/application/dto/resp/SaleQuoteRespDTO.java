package com.erp.sale.application.dto.resp;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 销售报价响应DTO
 * <p>用于返回销售报价的查询结果数据</p>
 *
 * @author ERP Team
 */
@Data
public class SaleQuoteRespDTO {
    /**
     * 报价单ID
     */
    private Long id;

    /**
     * 报价单编号
     */
    private String quoteNo;

    /**
     * 报价日期
     */
    private LocalDateTime quoteDate;

    /**
     * 客户ID
     */
    private Long customerId;

    /**
     * 有效期
     */
    private LocalDateTime validityPeriod;

    /**
     * 备注
     */
    private String remark;

    /**
     * 报价项列表
     */
    private List<SaleQuoteItemRespDTO> items;
}
