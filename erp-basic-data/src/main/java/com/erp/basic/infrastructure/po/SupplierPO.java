package com.erp.basic.infrastructure.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.erp.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 供应商表
 * 对应数据库表：supplier
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("supplier")
public class SupplierPO extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 供应商名称
     */
    @TableField("supplier_name")
    private String supplierName;
    /**
     * 供应商编码
     */
    @TableField("supplier_code")
    private String supplierCode;
    /**
     * 主营类别
     */
    @TableField("main_category")
    private String mainCategory;
    /**
     * 结算方式
     */
    @TableField("settlement_method")
    private String settlementMethod;
    /**
     * 供货周期
     */
    @TableField("supply_cycle")
    private String supplyCycle;
    /**
     * 纳税人类型
     */
    @TableField("taxpayer_type")
    private String taxpayerType;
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
