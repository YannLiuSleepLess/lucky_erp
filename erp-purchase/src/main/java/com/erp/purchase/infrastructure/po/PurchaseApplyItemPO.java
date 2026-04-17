package com.erp.purchase.infrastructure.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.erp.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 采购申请明细表
 * 对应数据库表：purchase_apply_item
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("purchase_apply_item")
public class PurchaseApplyItemPO extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 采购申请ID
     */
    @TableField("purchase_apply_id")
    private Long purchaseApplyId;

    /**
     * 物料ID
     */
    @TableField("material_id")
    private Long materialId;

    /**
     * 申请数量
     */
    @TableField("apply_quantity")
    private BigDecimal applyQuantity;

    /**
     * 用途
     */
    @TableField("purpose")
    private String purpose;
}
