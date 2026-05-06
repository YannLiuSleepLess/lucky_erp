package com.erp.sale.domain.dto.req;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 销售报价请求DTO
 * <p>用于接收创建或更新销售报价的请求数据</p>
 *
 * @author ERP Team
 */
@Data
public class SaleQuoteReqDTO {
    /**
     * 报价单ID（更新时必填）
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
     * 客户名称（冗余字段）
     */
    private String customerName;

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
    private List<SaleQuoteItemReqDTO> items;
}
