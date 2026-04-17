package com.erp.finance.application.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 应付账款数据传输对象
 * <p>用于在表现层和应用层之间传输应付账款相关数据</p>
 *
 * @author ERP System
 * @since 1.0
 */
@Data
public class AccountsPayableDTO {
    /**
     * 主键ID
     */
    private Long id;

    /**
     * 应付账款编号
     */
    private String payableNo;

    /**
     * 采购订单ID
     */
    private Long purchaseOrderId;

    /**
     * 采购订单编号（冗余字段）
     */
    private String purchaseOrderNo;

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 供应商名称（冗余字段）
     */
    private String supplierName;

    /**
     * 应付金额
     */
    private BigDecimal payableAmount;

    /**
     * 已付金额
     */
    private BigDecimal paidAmount;

    /**
     * 未付金额
     */
    private BigDecimal unpaidAmount;

    /**
     * 到期日期
     */
    private Date dueDate;

    /**
     * 状态：1-未付款，2-部分付款，3-已付款
     */
    private Integer status;

    /**
     * 付款记录列表
     */
    private List<PaymentRecordDTO> paymentRecords;
}
