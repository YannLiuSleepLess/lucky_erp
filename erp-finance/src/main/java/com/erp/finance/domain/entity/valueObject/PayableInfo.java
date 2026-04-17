package com.erp.finance.domain.entity.valueObject;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 应付账款信息值对象
 * <p>封装应付账款的核心业务数据，包括应付编号、金额、到期日期等</p>
 *
 * @author ERP System
 * @since 1.0
 */
@Data
public class PayableInfo {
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

    public PayableInfo() {
    }

    /**
     * 构造应付账款信息对象
     *
     * @param payableNo       应付账款编号
     * @param purchaseOrderId 采购订单ID
     * @param purchaseOrderNo 采购订单编号
     * @param supplierId      供应商ID
     * @param supplierName    供应商名称
     * @param payableAmount   应付金额
     * @param paidAmount      已付金额
     * @param unpaidAmount    未付金额
     * @param dueDate         到期日期
     * @param status          状态
     */
    public PayableInfo(String payableNo, Long purchaseOrderId, String purchaseOrderNo, Long supplierId, String supplierName, BigDecimal payableAmount, BigDecimal paidAmount, BigDecimal unpaidAmount, Date dueDate, Integer status) {
        this.payableNo = payableNo;
        this.purchaseOrderId = purchaseOrderId;
        this.purchaseOrderNo = purchaseOrderNo;
        this.supplierId = supplierId;
        this.supplierName = supplierName;
        this.payableAmount = payableAmount;
        this.paidAmount = paidAmount;
        this.unpaidAmount = unpaidAmount;
        this.dueDate = dueDate;
        this.status = status;
    }
}