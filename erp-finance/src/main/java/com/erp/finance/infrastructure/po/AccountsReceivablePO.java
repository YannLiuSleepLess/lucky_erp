package com.erp.finance.infrastructure.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.erp.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 应收账款表
 * 对应数据库表：accounts_receivable
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("accounts_receivable")
public class AccountsReceivablePO extends BaseEntity {
    /**
     * 应收编号
     */
    @TableField("receivable_no")
    private String receivableNo;

    /**
     * 销售订单ID
     */
    @TableField("sale_order_id")
    private Long saleOrderId;

    /**
     * 销售订单编号（冗余字段）
     */
    @TableField("sale_order_no")
    private String saleOrderNo;

    /**
     * 客户ID
     */
    @TableField("customer_id")
    private Long customerId;

    /**
     * 客户名称（冗余字段）
     */
    @TableField("customer_name")
    private String customerName;

    /**
     * 应收金额
     */
    @TableField("receivable_amount")
    private BigDecimal receivableAmount;

    /**
     * 已收金额
     */
    @TableField("collected_amount")
    private BigDecimal collectedAmount;

    /**
     * 未收金额
     */
    @TableField("uncollected_amount")
    private BigDecimal uncollectedAmount;

    /**
     * 到期日期
     */
    @TableField("due_date")
    private Date dueDate;

    /**
     * 状态
     */
    @TableField("status")
    private Integer status;
}
