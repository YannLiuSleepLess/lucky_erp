package com.erp.basic.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 供应商请求DTO
 * 用于创建和更新供应商信息
 *
 * @author ERP Team
 */
@Data
public class SupplierReqDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 供应商ID（更新时必填）
     */
    private Long id;

    /**
     * 租户ID
     */
    private Long tenantId;

    /**
     * 供应商名称（必填，最大100字符）
     */
    @NotBlank(message = "供应商名称不能为空")
    @Size(max = 100, message = "供应商名称长度不能超过100个字符")
    private String supplierName;

    /**
     * 供应商编码（必填，最大50字符）
     */
    @NotBlank(message = "供应商编码不能为空")
    @Size(max = 50, message = "供应商编码长度不能超过50个字符")
    private String supplierCode;

    /**
     * 主营品类（最大50字符）
     */
    @Size(max = 50, message = "主营品类长度不能超过50个字符")
    private String mainCategory;

    /**
     * 结算方式（最大50字符）
     */
    @Size(max = 50, message = "结算方式长度不能超过50个字符")
    private String settlementMethod;

    /**
     * 供货周期（最大50字符）
     */
    @Size(max = 50, message = "供货周期长度不能超过50个字符")
    private String supplyCycle;

    /**
     * 纳税人类型（最大50字符）
     */
    @Size(max = 50, message = "纳税人类型长度不能超过50个字符")
    private String taxpayerType;

    /**
     * 联系人（最大50字符）
     */
    @Size(max = 50, message = "联系人长度不能超过50个字符")
    private String contactPerson;

    /**
     * 联系电话（最大20字符）
     */
    @Size(max = 20, message = "联系电话长度不能超过20个字符")
    private String contactPhone;

    /**
     * 地址（最大200字符）
     */
    @Size(max = 200, message = "地址长度不能超过200个字符")
    private String address;

    /**
     * 信用等级（最大20字符）
     */
    @Size(max = 20, message = "信用等级长度不能超过20个字符")
    private String creditRating;

    /**
     * 统一社会信用代码（最大50字符）
     */
    @Size(max = 50, message = "统一社会信用代码长度不能超过50个字符")
    private String unifiedSocialCreditCode;

    /**
     * 状态
     */
    private Integer status;
}
