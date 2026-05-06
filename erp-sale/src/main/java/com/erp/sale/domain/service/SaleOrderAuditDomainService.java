package com.erp.sale.domain.service;

import com.erp.sale.domain.entity.SaleOrder;

/**
 * 销售订单审核领域服务接口
 *
 * @author ERP Team
 */
public interface SaleOrderAuditDomainService {
    /**
     * 审核通过订单
     *
     * @param saleOrder 销售订单
     */
    void approveOrder(SaleOrder saleOrder);

    /**
     * 审核拒绝订单
     *
     * @param saleOrder 销售订单
     */
    void rejectOrder(SaleOrder saleOrder);

    /**
     * 验证订单状态
     *
     * @param saleOrder 销售订单
     */
    void validateOrderStatus(SaleOrder saleOrder);
}
