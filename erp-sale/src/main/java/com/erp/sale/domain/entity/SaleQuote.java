package com.erp.sale.domain.entity;

import com.erp.sale.domain.entity.valueobject.SaleQuoteInfo;
import lombok.Data;

import java.util.List;

/**
 * 销售报价实体
 * <p>表示销售业务中的报价单聚合根，包含报价基本信息和报价项列表</p>
 *
 * @author ERP Team
 */
@Data
public class SaleQuote {
    /**
     * 报价单ID
     */
    private Long id;

    /**
     * 租户ID
     */
    private Long tenantId;

    /**
     * 报价信息值对象
     */
    private SaleQuoteInfo quoteInfo;

    /**
     * 报价项列表
     */
    private List<SaleQuoteItem> items;
}
