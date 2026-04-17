package com.erp.finance.infrastructure.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.erp.common.entity.BaseEntity;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 付款记录表
 * 对应数据库表：payment_record
 */
@Data
@TableName("payment_record")
public class PaymentRecordPO extends BaseEntity {
    /**
     * 付款编号
     */
    @TableField("payment_no")
    private String paymentNo;
    /**
     * 付款日期
     */
    @TableField("payment_date")
    private Date paymentDate;
    /**
     * 应付账款ID
     */
    @TableField("accounts_payable_id")
    private Long accountsPayableId;
    /**
     * 付款金额
     */
    @TableField("payment_amount")
    private BigDecimal paymentAmount;
    /**
     * 付款方式
     */
    @TableField("payment_method")
    private String paymentMethod;
    /**
     * 备注
     */
    @TableField("remark")
    private String remark;
}