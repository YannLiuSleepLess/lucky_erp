package com.erp.sale.domain.service.impl;

import com.erp.common.exception.BusinessException;
import com.erp.common.utils.BusinessNoGenerator;
import com.erp.sale.constant.SaleOrderStatusConstant;
import com.erp.sale.constant.SaleQuoteStatusConstant;
import com.erp.sale.domain.entity.SaleOrder;
import com.erp.sale.domain.entity.SaleOrderItem;
import com.erp.sale.domain.entity.SaleQuote;
import com.erp.sale.domain.entity.SaleQuoteItem;
import com.erp.sale.domain.entity.valueobject.SaleOrderInfo;
import com.erp.sale.domain.service.QuoteToOrderDomainService;
import com.erp.sale.exception.SaleErrorCodeEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 报价转订单领域服务实现
 *
 * @author ERP Team
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class QuoteToOrderDomainServiceImpl implements QuoteToOrderDomainService {

    private final BusinessNoGenerator businessNoGenerator;

    @Override
    public SaleOrder convertQuoteToOrder(SaleQuote saleQuote) {
        validateQuoteStatus(saleQuote);

        // 调试日志：检查报价信息
        log.info("报价转订单 - 报价ID: {}, 客户ID: {}, 客户名称: {}, 状态: {}",
                saleQuote.getId(),
                saleQuote.getQuoteInfo().getCustomerId(),
                saleQuote.getQuoteInfo().getCustomerName(),
                saleQuote.getQuoteInfo().getStatus());

        SaleOrder saleOrder = new SaleOrder();
        saleOrder.setTenantId(saleQuote.getTenantId());

        // 创建订单信息值对象
        String orderNo = businessNoGenerator.generateSaleOrderNo();
        var orderInfo = new SaleOrderInfo(
                orderNo,
                saleQuote.getQuoteInfo().getQuoteDate(),
                saleQuote.getQuoteInfo().getCustomerId(),
                saleQuote.getQuoteInfo().getCustomerName(),
                BigDecimal.ZERO, // 稍后计算
                SaleOrderStatusConstant.STATUS_PENDING, // 待审核
                saleQuote.getQuoteInfo().getRemark()
        );
        saleOrder.setOrderInfo(orderInfo);

        BigDecimal totalAmount = BigDecimal.ZERO;
        if (saleQuote.getItems() != null && !saleQuote.getItems().isEmpty()) {
            List<SaleOrderItem> items = new ArrayList<>();
            for (SaleQuoteItem quoteItem : saleQuote.getItems()) {
                SaleOrderItem orderItem = new SaleOrderItem();
                orderItem.setMaterialId(quoteItem.getMaterialId());
                orderItem.setQuantity(quoteItem.getQuantity());
                orderItem.setUnitPrice(quoteItem.getQuoteUnitPrice());
                orderItem.setSubtotal(quoteItem.getSubtotal());
                totalAmount = totalAmount.add(quoteItem.getSubtotal());
                items.add(orderItem);
            }
            saleOrder.setItems(items);
        }

        // 更新总金额（需要重新创建值对象）
        var updatedOrderInfo = new SaleOrderInfo(
                orderInfo.getOrderNo(),
                orderInfo.getSaleDate(),
                orderInfo.getCustomerId(),
                orderInfo.getCustomerName(),
                totalAmount,
                orderInfo.getStatus(),
                orderInfo.getRemark()
        );
        saleOrder.setOrderInfo(updatedOrderInfo);

        return saleOrder;
    }

    @Override
    public void validateQuoteStatus(SaleQuote saleQuote) {
        Integer status = saleQuote.getQuoteInfo().getStatus();
        if (status == null) {
            throw new BusinessException(SaleErrorCodeEnum.SALE_QUOTE_STATUS_INVALID_FOR_CONVERT);
        }
        if (status != SaleQuoteStatusConstant.STATUS_DRAFT) {
            throw new BusinessException(SaleErrorCodeEnum.SALE_QUOTE_STATUS_INVALID_FOR_CONVERT);
        }
    }
}
