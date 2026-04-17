package com.erp.sale.domain.service.impl;

import com.erp.common.utils.BusinessNoGenerator;
import com.erp.sale.constant.SaleOrderStatusConstant;
import com.erp.sale.domain.entity.SaleOrder;
import com.erp.sale.domain.entity.SaleOrderItem;
import com.erp.sale.domain.entity.SaleQuote;
import com.erp.sale.domain.entity.SaleQuoteItem;
import com.erp.sale.domain.service.QuoteToOrderDomainService;
import lombok.RequiredArgsConstructor;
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
public class QuoteToOrderDomainServiceImpl implements QuoteToOrderDomainService {

    private final BusinessNoGenerator businessNoGenerator;

    @Override
    public SaleOrder convertQuoteToOrder(SaleQuote saleQuote) {
        validateQuoteStatus(saleQuote);
        SaleOrder saleOrder = new SaleOrder();
        saleOrder.setTenantId(saleQuote.getTenantId());

        // 创建订单信息值对象
        String orderNo = businessNoGenerator.generateSaleOrderNo();
        var orderInfo = new com.erp.sale.domain.entity.valueobject.SaleOrderInfo(
                orderNo,
                saleQuote.getQuoteInfo().getQuoteDate(),
                saleQuote.getQuoteInfo().getCustomerId(),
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
        var updatedOrderInfo = new com.erp.sale.domain.entity.valueobject.SaleOrderInfo(
                orderInfo.getOrderNo(),
                orderInfo.getSaleDate(),
                orderInfo.getCustomerId(),
                totalAmount,
                orderInfo.getStatus(),
                orderInfo.getRemark()
        );
        saleOrder.setOrderInfo(updatedOrderInfo);

        return saleOrder;
    }

    @Override
    public void validateQuoteStatus(SaleQuote saleQuote) {
        // 注意：数据库表中没有status字段，此验证暂时注释
        // if (saleQuote.getQuoteInfo().getStatus() != SaleQuoteStatusConstant.STATUS_CONFIRMED) { // 已确认
        //     throw new IllegalArgumentException("报价单状态不是已确认，无法转换为订单");
        // }
    }
}
