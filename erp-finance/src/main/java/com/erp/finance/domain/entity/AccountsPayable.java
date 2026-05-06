package com.erp.finance.domain.entity;

import com.erp.finance.domain.entity.valueObject.PayableInfo;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 应付账款实体
 * <p>表示企业因采购业务产生的应付未付款项，包含应付信息和付款记录</p>
 *
 * @author ERP System
 * @since 1.0
 */
@Data
public class AccountsPayable {
    /**
     * 主键ID
     */
    private Long id;

    /**
     * 租户ID
     */
    private Long tenantId;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 应付账款信息
     */
    private PayableInfo payableInfo;

    /**
     * 付款记录列表
     */
    private List<PaymentRecord> paymentRecords;

    public AccountsPayable() {
    }

    /**
     * 构造应付账款对象
     *
     * @param payableInfo    应付账款信息
     * @param paymentRecords 付款记录列表
     */
    public AccountsPayable(PayableInfo payableInfo, List<PaymentRecord> paymentRecords) {
        this.payableInfo = payableInfo;
        this.paymentRecords = paymentRecords;
    }

    /**
     * 添加付款记录
     *
     * @param paymentRecord 付款记录
     */
    public void addPaymentRecord(PaymentRecord paymentRecord) {
        if (paymentRecords == null) {
            paymentRecords = new ArrayList<>();
        }
        paymentRecords.add(paymentRecord);
    }
}