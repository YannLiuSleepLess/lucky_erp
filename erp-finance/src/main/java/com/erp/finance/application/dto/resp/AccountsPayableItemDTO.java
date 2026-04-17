package com.erp.finance.application.dto.resp;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * 应付账款分页响应项DTO
 * <p>用于返回应付账款分页查询的结果数据项</p>
 *
 * @author ERP System
 * @since 1.0
 */
@Data
public class AccountsPayableItemDTO implements Serializable {
    private static final long serialVersionUID = 1L;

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
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
