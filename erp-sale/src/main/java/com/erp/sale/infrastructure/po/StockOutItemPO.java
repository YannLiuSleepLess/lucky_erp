package com.erp.sale.infrastructure.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.erp.common.entity.BaseEntity;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 销售出库单项持久化对象
 * <p>对应数据库表stock_out_item，用于销售出库项数据的持久化存储</p>
 *
 * @author ERP Team
 */
@Data
@TableName("stock_out_item")
public class StockOutItemPO extends BaseEntity {
    /**
     * 销售出库单ID（外键）
     */
    @TableField("stock_out_id")
    private Long stockOutId;

    /**
     * 物料ID
     */
    @TableField("material_id")
    private Long materialId;

    /**
     * 出库数量
     */
    @TableField("stock_out_quantity")
    private BigDecimal stockOutQuantity;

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

    /**
     * 批次号
     */
    @TableField("batch_no")
    private String batchNo;

    /**
     * 库位号
     */
    @TableField("location_no")
    private String locationNo;
}
