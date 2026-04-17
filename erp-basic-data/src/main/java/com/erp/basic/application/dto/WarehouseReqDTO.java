package com.erp.basic.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 仓库请求DTO
 * 用于创建和更新仓库信息
 *
 * @author ERP Team
 */
@Data
public class WarehouseReqDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 仓库ID（更新时必填）
     */
    private Long id;

    /**
     * 租户ID
     */
    private Long tenantId;

    /**
     * 仓库名称（必填，最大100字符）
     */
    @NotBlank(message = "仓库名称不能为空")
    @Size(max = 100, message = "仓库名称长度不能超过100个字符")
    private String warehouseName;

    /**
     * 仓库编码（必填，最大50字符）
     */
    @NotBlank(message = "仓库编码不能为空")
    @Size(max = 50, message = "仓库编码长度不能超过50个字符")
    private String warehouseCode;

    /**
     * 区域（最大100字符）
     */
    @Size(max = 100, message = "区域长度不能超过100个字符")
    private String region;

    /**
     * 地址（最大200字符）
     */
    @Size(max = 200, message = "地址长度不能超过200个字符")
    private String address;

    /**
     * 负责人（最大50字符）
     */
    @Size(max = 50, message = "负责人长度不能超过50个字符")
    private String manager;

    /**
     * 联系电话（最大20字符）
     */
    @Size(max = 20, message = "联系电话长度不能超过20个字符")
    private String contactPhone;

    /**
     * 存储容量
     */
    private BigDecimal storageCapacity;

    /**
     * 允许负库存（0：不允许，1：允许）
     */
    private Integer allowNegativeInventory;

    /**
     * 状态（1：启用，2：禁用）
     */
    private Integer status;
}
