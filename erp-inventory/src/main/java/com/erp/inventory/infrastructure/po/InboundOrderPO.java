package com.erp.inventory.infrastructure.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.erp.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 入库单表
 * 对应数据库表：inbound_order
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("inbound_order")
public class InboundOrderPO extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 入库编号
     */
    @TableField("inbound_no")
    private String inboundNo;

    /**
     * 入库日期
     */
    @TableField("inbound_date")
    private LocalDateTime inboundDate;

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
     * 总金额
     */
    @TableField("total_amount")
    private BigDecimal totalAmount;

    /**
     * 状态（1：待确认，2：已完成，3：已取消）
     */
    @TableField("status")
    private Integer status;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;
}
