package com.erp.sale.infrastructure.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.erp.common.entity.BaseEntity;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 销售订单项持久化对象
 * <p>对应数据库表sale_order_item，用于销售订单项数据的持久化存储</p>
 *
 * @author ERP Team
 */
@Data
@TableName("sale_order_item")
public class SaleOrderItemPO extends BaseEntity {
    /**
     * 销售订单ID（外键）
     */
    @TableField("sale_order_id")
    private Long saleOrderId;

    /**
     * 物料ID
     */
    @TableField("material_id")
    private Long materialId;

    /**
     * 数量
     */
    @TableField("quantity")
    private BigDecimal quantity;

    /**
     * 单价
     */
    @TableField("unit_price")
    private BigDecimal unitPrice;

    /**
     * 小计金额
     */
    @TableField("subtotal")
    private BigDecimal subtotal;
}
