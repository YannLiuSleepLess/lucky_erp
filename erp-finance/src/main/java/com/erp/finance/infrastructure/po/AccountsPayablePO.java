package com.erp.finance.infrastructure.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.erp.common.entity.BaseEntity;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 应付账款表
 * 对应数据库表：accounts_payable
 */
@Data
@TableName("accounts_payable")
public class AccountsPayablePO extends BaseEntity {
    /**
     * 应付编号
     */
    @TableField("payable_no")
    private String payableNo;

    /**
     * 采购订单ID
     */
    @TableField("purchase_order_id")
    private Long purchaseOrderId;

    /**
     * 采购订单编号（冗余字段）
     */
    @TableField("purchase_order_no")
    private String purchaseOrderNo;

    /**
     * 供应商ID
     */
    @TableField("supplier_id")
    private Long supplierId;

    /**
     * 供应商名称（冗余字段）
     */
    @TableField("supplier_name")
    private String supplierName;

    /**
     * 应付金额
     */
    @TableField("payable_amount")
    private BigDecimal payableAmount;

    /**
     * 已付金额
     */
    @TableField("paid_amount")
    private BigDecimal paidAmount;

    /**
     * 未付金额
     */
    @TableField("unpaid_amount")
    private BigDecimal unpaidAmount;

    /**
     * 到期日期
     */
    @TableField("due_date")
    private Date dueDate;

    /**
     * 状态（1：未付款，2：部分付款，3：已付款）
     */
    @TableField("status")
    private Integer status;
}