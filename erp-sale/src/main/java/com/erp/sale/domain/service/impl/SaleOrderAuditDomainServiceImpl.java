package com.erp.sale.domain.service.impl;

import com.erp.common.exception.BusinessException;
import com.erp.sale.constant.SaleOrderStatusConstant;
import com.erp.sale.domain.entity.SaleOrder;
import com.erp.sale.domain.entity.valueobject.SaleOrderInfo;
import com.erp.sale.domain.service.SaleOrderAuditDomainService;
import com.erp.sale.exception.SaleErrorCodeEnum;
import org.springframework.stereotype.Service;

/**
 * 销售订单审核领域服务实现
 *
 * @author ERP Team
 */
@Service
public class SaleOrderAuditDomainServiceImpl implements SaleOrderAuditDomainService {
    @Override
    public void approveOrder(SaleOrder saleOrder) {
        validateOrderStatus(saleOrder);
        // 由于SaleOrderInfo是不可变值对象，需要创建新的值对象
        var oldInfo = saleOrder.getOrderInfo();
        var newInfo = new SaleOrderInfo(
                oldInfo.getOrderNo(),
                oldInfo.getSaleDate(),
                oldInfo.getCustomerId(),
                oldInfo.getCustomerName(),
                oldInfo.getTotalAmount(),
                SaleOrderStatusConstant.STATUS_AUDITED,
                oldInfo.getRemark()
        );
        saleOrder.setOrderInfo(newInfo);
    }

    @Override
    public void rejectOrder(SaleOrder saleOrder) {
        validateOrderStatus(saleOrder);
        // 由于SaleOrderInfo是不可变值对象，需要创建新的值对象
        var oldInfo = saleOrder.getOrderInfo();
        var newInfo = new SaleOrderInfo(
                oldInfo.getOrderNo(),
                oldInfo.getSaleDate(),
                oldInfo.getCustomerId(),
                oldInfo.getCustomerName(),
                oldInfo.getTotalAmount(),
                SaleOrderStatusConstant.STATUS_CANCELLED,
                oldInfo.getRemark()
        );
        saleOrder.setOrderInfo(newInfo);
    }

    @Override
    public void validateOrderStatus(SaleOrder saleOrder) {
        if (saleOrder.getOrderInfo().getStatus() != SaleOrderStatusConstant.STATUS_PENDING) { // 待审核
            throw new BusinessException(SaleErrorCodeEnum.SALE_ORDER_STATUS_NOT_PENDING);
        }
    }
}
