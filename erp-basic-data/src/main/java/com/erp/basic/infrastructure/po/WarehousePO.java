package com.erp.basic.infrastructure.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.erp.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 仓库表
 * 对应数据库表：warehouse
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("warehouse")
public class WarehousePO extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 仓库名称
     */
    @TableField("warehouse_name")
    private String warehouseName;
    /**
     * 仓库编码
     */
    @TableField("warehouse_code")
    private String warehouseCode;
    /**
     * 区域
     */
    @TableField("region")
    private String region;
    /**
     * 地址
     */
    @TableField("address")
    private String address;
    /**
     * 负责人
     */
    @TableField("manager")
    private String manager;
    /**
     * 联系电话
     */
    @TableField("contact_phone")
    private String contactPhone;
    /**
     * 存储容量
     */
    @TableField("storage_capacity")
    private BigDecimal storageCapacity;
    /**
     * 允许负库存
     */
    @TableField("allow_negative_inventory")
    private Integer allowNegativeInventory;
    /**
     * 状态
     */
    @TableField("status")
    private Integer status;
}
