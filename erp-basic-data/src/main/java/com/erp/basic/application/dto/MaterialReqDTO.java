package com.erp.basic.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 物料请求DTO
 * 用于创建和更新物料信息
 *
 * @author ERP Team
 */
@Data
public class MaterialReqDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 物料ID（更新时必填）
     */
    private Long id;

    /**
     * 租户ID
     */
    private Long tenantId;

    /**
     * 物料名称（必填，最大100字符）
     */
    @NotBlank(message = "物料名称不能为空")
    @Size(max = 100, message = "物料名称长度不能超过100个字符")
    private String materialName;

    /**
     * 物料编码（必填，最大50字符）
     */
    @NotBlank(message = "物料编码不能为空")
    @Size(max = 50, message = "物料编码长度不能超过50个字符")
    private String materialCode;

    /**
     * 规格（最大100字符）
     */
    @Size(max = 100, message = "规格长度不能超过100个字符")
    private String spec;

    /**
     * 单位（必填，最大20字符）
     */
    @NotBlank(message = "单位不能为空")
    @Size(max = 20, message = "单位长度不能超过20个字符")
    private String unit;

    /**
     * 单价（已废弃，请使用 supplyPrice 或 purchaseReferencePrice）
     *
     * @deprecated 语义不明确，建议使用供应关系中的 supplyPrice
     */
    @Deprecated
    private BigDecimal price;

    /**
     * 分类（最大50字符）
     */
    @Size(max = 50, message = "分类长度不能超过50个字符")
    private String category;

    /**
     * 品牌（最大50字符）
     */
    @Size(max = 50, message = "品牌长度不能超过50个字符")
    private String brand;

    /**
     * 采购参考价
     */
    private BigDecimal purchaseReferencePrice;

    /**
     * 销售参考价
     */
    private BigDecimal saleReferencePrice;

    /**
     * 备注（最大200字符）
     */
    @Size(max = 200, message = "备注长度不能超过200个字符")
    private String remark;
}
