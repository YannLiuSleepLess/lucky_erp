package com.erp.finance.application.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 付款记录数据传输对象
 * <p>用于在表现层和应用层之间传输付款记录相关数据</p>
 *
 * @author ERP System
 * @since 1.0
 */
@Data
public class PaymentRecordDTO {
    /**
     * 主键ID
     */
    private Long id;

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

    /**
     * 关联的应付账款ID
     */
    private Long accountsPayableId;
}
