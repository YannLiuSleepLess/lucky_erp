package com.erp.basic.infrastructure.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.erp.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 物料供应商关系表
 * 对应数据库表：material_supplier_relation
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("material_supplier_relation")
public class MaterialSupplierRelationPO extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 物料ID
     */
    @TableField("material_id")
    private Long materialId;

    /**
     * 供应商ID
     */
    @TableField("supplier_id")
    private Long supplierId;

    /**
     * 供应价格
     */
    @TableField("supply_price")
    private BigDecimal supplyPrice;

    /**
     * 交货天数
     */
    @TableField("delivery_days")
    private Integer deliveryDays;

    /**
     * 是否默认供应商（0：否，1：是）
     */
    @TableField("is_default")
    private Integer isDefault;

    /**
     * 状态（1：可供应，2：暂停供应，3：停止供应）
     * 注意：此状态仅表示该物料与该供应商的供应关系状态
     * 实际可用性还需结合 supplier 表的 cooperation_status 判断
     */
    @TableField("status")
    private Integer status;
}
