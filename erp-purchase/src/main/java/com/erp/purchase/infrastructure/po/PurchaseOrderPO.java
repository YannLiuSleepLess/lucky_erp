package com.erp.purchase.infrastructure.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.erp.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 采购订单表
 * 对应数据库表：purchase_order
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("purchase_order")
public class PurchaseOrderPO extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 订单编号
     */
    @TableField("order_no")
    private String orderNo;

    /**
     * 采购日期
     */
    @TableField("purchase_date")
    private LocalDateTime purchaseDate;

    /**
     * 供应商ID
     */
    @TableField("supplier_id")
    private Long supplierId;

    /**
     * 供应商名称（冗余字段）
     */
    @TableField("supplier_name")
    private String supplierName;

    /**
     * 总金额
     */
    @TableField("total_amount")
    private BigDecimal totalAmount;

    /**
     * 状态（1：待审核，2：已审核，3：已完成，4：已取消）
     */
    @TableField("status")
    private Integer status;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;

    /**
     * 来源申请单ID(手动创建时为null)
     */
    @TableField("source_apply_id")
    private Long sourceApplyId;
}
