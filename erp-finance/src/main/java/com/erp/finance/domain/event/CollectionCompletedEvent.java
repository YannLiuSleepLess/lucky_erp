package com.erp.finance.domain.event;

import com.erp.common.event.BaseDomainEvent;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 收款完成事件（应收账款结清）
 * <p>财务收款完成后发布，通知销售微服务更新订单状态</p>
 *
 * @author ERP Team
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class CollectionCompletedEvent extends BaseDomainEvent {

    private static final long serialVersionUID = 1L;

    /**
     * 应收账款ID
     */
    private Long accountsReceivableId;

    /**
     * 销售订单ID
     */
    private Long saleOrderId;

    /**
     * 客户ID
     */
    private Long customerId;

    /**
     * 收款金额
     */
    private BigDecimal collectionAmount;

    /**
     * 收款日期
     */
    private Date collectionDate;

    /**
     * 收款方式
     */
    private String collectionMethod;

    public CollectionCompletedEvent(Long tenantId, Long accountsReceivableId, Long saleOrderId,
                                    Long customerId, BigDecimal collectionAmount, Date collectionDate, String collectionMethod) {
        super(tenantId, "erp-finance");
        this.accountsReceivableId = accountsReceivableId;
        this.saleOrderId = saleOrderId;
        this.customerId = customerId;
        this.collectionAmount = collectionAmount;
        this.collectionDate = collectionDate;
        this.collectionMethod = collectionMethod;
    }
}