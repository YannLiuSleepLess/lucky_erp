package com.erp.finance.domain.event;

import com.erp.common.event.BaseDomainEvent;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 付款完成事件
 * <p>财务付款完成后发布，通知采购微服务更新订单付款状态</p>
 *
 * @author ERP Team
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class PaymentCompletedEvent extends BaseDomainEvent {

    private static final long serialVersionUID = 1L;

    /**
     * 应付账款ID
     */
    private Long accountsPayableId;

    /**
     * 采购订单ID
     */
    private Long purchaseOrderId;

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 付款金额
     */
    private BigDecimal paymentAmount;

    /**
     * 付款日期
     */
    private Date paymentDate;

    /**
     * 付款方式
     */
    private String paymentMethod;

    public PaymentCompletedEvent(Long tenantId, Long accountsPayableId, Long purchaseOrderId,
                                 Long supplierId, BigDecimal paymentAmount, Date paymentDate, String paymentMethod) {
        super(tenantId, "erp-finance");
        this.accountsPayableId = accountsPayableId;
        this.purchaseOrderId = purchaseOrderId;
        this.supplierId = supplierId;
        this.paymentAmount = paymentAmount;
        this.paymentDate = paymentDate;
        this.paymentMethod = paymentMethod;
    }
}
