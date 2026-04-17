package com.erp.finance.domain.entity.valueObject;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 付款信息值对象
 * <p>封装付款记录的核心业务数据，包括付款编号、金额、方式等</p>
 *
 * @author ERP System
 * @since 1.0
 */
@Data
public class PaymentInfo {
    /**
     * 付款编号
     */
    private String paymentNo;

    /**
     * 付款日期
     */
    private Date paymentDate;

    /**
     * 付款金额
     */
    private BigDecimal paymentAmount;

    /**
     * 付款方式
     */
    private String paymentMethod;

    /**
     * 备注
     */
    private String remark;

    public PaymentInfo() {
    }

    /**
     * 构造付款信息对象
     *
     * @param paymentNo     付款编号
     * @param paymentDate   付款日期
     * @param paymentAmount 付款金额
     * @param paymentMethod 付款方式
     * @param remark        备注
     */
    public PaymentInfo(String paymentNo, Date paymentDate, BigDecimal paymentAmount, String paymentMethod, String remark) {
        this.paymentNo = paymentNo;
        this.paymentDate = paymentDate;
        this.paymentAmount = paymentAmount;
        this.paymentMethod = paymentMethod;
        this.remark = remark;
    }
}