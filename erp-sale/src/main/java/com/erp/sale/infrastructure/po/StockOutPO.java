package com.erp.sale.infrastructure.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.erp.common.entity.BaseEntity;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 销售出库单持久化对象
 * <p>对应数据库表stock_out，用于销售出库数据的持久化存储</p>
 *
 * @author ERP Team
 */
@Data
@TableName("stock_out")
public class StockOutPO extends BaseEntity {
    /**
     * 出库单编号
     */
    @TableField("stock_out_no")
    private String stockOutNo;

    /**
     * 出库日期
     */
    @TableField("stock_out_date")
    private LocalDateTime stockOutDate;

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
     * 销售订单ID
     */
    @TableField("sale_order_id")
    private Long saleOrderId;

    /**
     * 销售订单编号（冗余字段）
     */
    @TableField("order_no")
    private String orderNo;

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
     * 出库单状态
     */
    @TableField("status")
    private Integer status;

    /**
     * 出库总金额
     */
    @TableField("total_amount")
    private BigDecimal totalAmount;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;
}
