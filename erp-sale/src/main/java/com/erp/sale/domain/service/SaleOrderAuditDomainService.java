package com.erp.sale.domain.service;

import com.erp.sale.domain.entity.SaleOrder;

/**
 * 销售订单审核领域服务接口
 *
 * @author ERP Team
 */
public interface SaleOrderAuditDomainService {
    /**
     * 审核订单
     *
     * @param saleOrder 销售订单
     * @param approved  是否通过
     */
    void auditOrder(SaleOrder saleOrder, boolean approved);

    /**
     * 验证订单状态
     *
     * @param saleOrder 销售订单
     */
    void validateOrderStatus(SaleOrder saleOrder);
}
