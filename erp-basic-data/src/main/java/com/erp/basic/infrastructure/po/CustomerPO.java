package com.erp.basic.infrastructure.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.erp.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 客户表
 * 对应数据库表：customer
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("customer")
public class CustomerPO extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 客户名称
     */
    @TableField("customer_name")
    private String customerName;
    /**
     * 客户编码
     */
    @TableField("customer_code")
    private String customerCode;
    /**
     * 行业
     */
    @TableField("industry")
    private String industry;
    /**
     * 结算方式
     */
    @TableField("settlement_method")
    private String settlementMethod;
    /**
     * 对账周期
     */
    @TableField("reconciliation_cycle")
    private String reconciliationCycle;
    /**
     * 联系人
     */
    @TableField("contact_person")
    private String contactPerson;
    /**
     * 联系电话
     */
    @TableField("contact_phone")
    private String contactPhone;
    /**
     * 地址
     */
    @TableField("address")
    private String address;
    /**
     * 备注
     */
    @TableField("remark")
    private String remark;
    /**
     * 信用等级
     */
    @TableField("credit_rating")
    private String creditRating;
    /**
     * 统一社会信用代码
     */
    @TableField("unified_social_credit_code")
    private String unifiedSocialCreditCode;
    /**
     * 状态（1：启用，2：禁用）
     */
    @TableField("status")
    private Integer status;
}
