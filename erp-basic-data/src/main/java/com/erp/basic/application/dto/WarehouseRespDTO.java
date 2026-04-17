package com.erp.basic.application.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class WarehouseRespDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 仓库ID
     */
    private Long id;

    /**
     * 租户ID
     */
    private Long tenantId;

    /**
     * 仓库名称
     */
    private String warehouseName;

    /**
     * 仓库编码
     */
    private String warehouseCode;

    /**
     * 区域
     */
    private String region;

    /**
     * 地址
     */
    private String address;

    /**
     * 负责人
     */
    private String manager;

    /**
     * 联系电话
     */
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

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 创建人ID
     */
    private Long createdBy;
}
