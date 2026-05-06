package com.erp.inventory.infrastructure.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.erp.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 出库单表
 * 对应数据库表：outbound_order
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("outbound_order")
public class OutboundOrderPO extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 出库编号
     */
    @TableField("outbound_no")
    private String outboundNo;

    /**
     * 出库日期
     */
    @TableField("outbound_date")
    private LocalDateTime outboundDate;

    /**
     * 销售订单ID
     */
    @TableField("sale_order_id")
    private Long saleOrderId;

    /**
     * 销售订单编号（冗余字段）
     */
    @TableField("sale_order_no")
    private String saleOrderNo;

    /**
     * 仓库ID
     */
    @TableField("warehouse_id")
    private Long warehouseId;

    /**
     * 仓库名称（冗余字段）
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
