package com.erp.finance.domain.entity;

import com.erp.finance.domain.entity.valueObject.PaymentInfo;
import lombok.Data;

/**
 * 付款记录实体
 * <p>记录向供应商付款的详细信息，包括付款信息和关联的应付账款</p>
 *
 * @author ERP System
 * @since 1.0
 */
@Data
public class PaymentRecord {
    /**
     * 主键ID
     */
    private Long id;

    /**
     * 租户ID
     */
    private Long tenantId;

    /**
     * 付款信息
     */
    private PaymentInfo paymentInfo;

    /**
     * 关联的应付账款ID
     */
    private Long accountsPayableId;

    public PaymentRecord() {
    }

    /**
     * 构造付款记录对象
     *
     * @param paymentInfo       付款信息
     * @param accountsPayableId 关联的应付账款ID
     */
    public PaymentRecord(PaymentInfo paymentInfo, Long accountsPayableId) {
        this.paymentInfo = paymentInfo;
        this.accountsPayableId = accountsPayableId;
    }
}