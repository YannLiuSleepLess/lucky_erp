package com.erp.finance.domain.entity.valueObject;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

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
@NoArgsConstructor
@AllArgsConstructor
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


}