package com.erp.sale.domain.service;

import com.erp.sale.domain.entity.SaleOrder;
import com.erp.sale.domain.entity.SaleQuote;

/**
 * 报价转订单领域服务接口
 *
 * @author ERP Team
 */
public interface QuoteToOrderDomainService {
    /**
     * 将报价单转换为订单
     *
     * @param saleQuote 销售报价单
     * @return 销售订单
     */
    SaleOrder convertQuoteToOrder(SaleQuote saleQuote);

    /**
     * 验证报价单状态
     *
     * @param saleQuote 销售报价单
     */
    void validateQuoteStatus(SaleQuote saleQuote);
}
