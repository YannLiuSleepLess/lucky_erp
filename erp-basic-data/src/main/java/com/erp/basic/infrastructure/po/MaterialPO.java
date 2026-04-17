package com.erp.basic.infrastructure.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.erp.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 物料表
 * 对应数据库表：material
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("material")
public class MaterialPO extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 物料名称
     */
    @TableField("material_name")
    private String materialName;
    /**
     * 物料编码
     */
    @TableField("material_code")
    private String materialCode;
    /**
     * 规格
     */
    @TableField("spec")
    private String spec;
    /**
     * 单位
     */
    @TableField("unit")
    private String unit;
    /**
     * 价格
     */
    @TableField("price")
    private BigDecimal price;
    /**
     * 分类
     */
    @TableField("category")
    private String category;
    /**
     * 品牌
     */
    @TableField("brand")
    private String brand;
    /**
     * 采购参考价
     */
    @TableField("purchase_reference_price")
    private BigDecimal purchaseReferencePrice;
    /**
     * 销售参考价
     */
    @TableField("sale_reference_price")
    private BigDecimal saleReferencePrice;
    /**
     * 备注
     */
    @TableField("remark")
    private String remark;
    /**
     * 状态（1：启用，2：禁用）
     */
    @TableField("status")
    private Integer status;
}
