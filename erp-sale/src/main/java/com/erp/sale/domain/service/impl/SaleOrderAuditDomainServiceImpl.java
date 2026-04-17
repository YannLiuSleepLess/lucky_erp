package com.erp.sale.domain.service.impl;

import com.erp.sale.constant.SaleOrderStatusConstant;
import com.erp.sale.domain.entity.SaleOrder;
import com.erp.sale.domain.service.SaleOrderAuditDomainService;
import org.springframework.stereotype.Service;

/**
 * 销售订单审核领域服务实现
 *
 * @author ERP Team
 */
@Service
public class SaleOrderAuditDomainServiceImpl implements SaleOrderAuditDomainService {
    @Override
    public void auditOrder(SaleOrder saleOrder, boolean approved) {
        validateOrderStatus(saleOrder);
        // 由于SaleOrderInfo是不可变值对象，需要创建新的值对象
        var oldInfo = saleOrder.getOrderInfo();
        var newInfo = new com.erp.sale.domain.entity.valueobject.SaleOrderInfo(
                oldInfo.getOrderNo(),
                oldInfo.getSaleDate(),
                oldInfo.getCustomerId(),
                oldInfo.getTotalAmount(),
                approved ? SaleOrderStatusConstant.STATUS_AUDITED : SaleOrderStatusConstant.STATUS_CANCELLED,
                oldInfo.getRemark()
        );
        saleOrder.setOrderInfo(newInfo);
    }

    @Override
    public void validateOrderStatus(SaleOrder saleOrder) {
        if (saleOrder.getOrderInfo().getStatus() != SaleOrderStatusConstant.STATUS_PENDING) { // 待审核
            throw new IllegalArgumentException("订单状态不是待审核，无法进行审核操作");
        }
    }
}
