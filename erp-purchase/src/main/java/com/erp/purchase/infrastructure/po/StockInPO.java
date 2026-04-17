package com.erp.purchase.infrastructure.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.erp.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 采购入库单表
 * 对应数据库表：stock_in
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("stock_in")
public class StockInPO extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 入库单号
     */
    @TableField("stock_in_no")
    private String stockInNo;

    /**
     * 入库日期
     */
    @TableField("stock_in_date")
    private LocalDateTime stockInDate;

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
     * 采购订单ID
     */
    @TableField("purchase_order_id")
    private Long purchaseOrderId;

    /**
     * 采购订单编号（冗余字段）
     */
    @TableField("purchase_order_no")
    private String purchaseOrderNo;

    /**
     * 仓库ID
     */
    @TableField("warehouse_id")
    private Long warehouseId;

    /**
     * 入库仓库名称（冗余字段）
     */
    @TableField("warehouse_name")
    private String warehouseName;

    /**
     * 状态（1：待确认，2：已确认，3：已完成，4：已取消）
     */
    @TableField("status")
    private Integer status;

    /**
     * 总金额
     */
    @TableField("total_amount")
    private BigDecimal totalAmount;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;
}
