package com.erp.sale.infrastructure.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.erp.common.entity.BaseEntity;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 销售订单持久化对象
 * <p>对应数据库表sale_order，用于销售订单数据的持久化存储</p>
 *
 * @author ERP Team
 */
@Data
@TableName("sale_order")
public class SaleOrderPO extends BaseEntity {
    /**
     * 订单编号
     */
    @TableField("order_no")
    private String orderNo;

    /**
     * 销售日期
     */
    @TableField("sale_date")
    private LocalDateTime saleDate;

    /**
     * 客户ID
     */
    @TableField("customer_id")
    private Long customerId;

    /**
     * 客户名称（冗余字段）
     */
    @TableField("customer_name")
    private String customerName;

    /**
     * 订单总金额
     */
    @TableField("total_amount")
    private BigDecimal totalAmount;

    /**
     * 订单状态
     */
    @TableField("status")
    private Integer status;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;
}
