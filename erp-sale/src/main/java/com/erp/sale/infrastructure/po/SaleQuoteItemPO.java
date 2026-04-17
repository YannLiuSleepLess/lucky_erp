package com.erp.sale.infrastructure.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.erp.common.entity.BaseEntity;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 销售报价项持久化对象
 * <p>对应数据库表sale_quote_item，用于销售报价项数据的持久化存储</p>
 *
 * @author ERP Team
 */
@Data
@TableName("sale_quote_item")
public class SaleQuoteItemPO extends BaseEntity {
    /**
     * 销售报价单ID（外键）
     */
    @TableField("sale_quote_id")
    private Long saleQuoteId;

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
     * 报价单价
     */
    @TableField("quote_unit_price")
    private BigDecimal quoteUnitPrice;

    /**
     * 小计金额
     */
    @TableField("subtotal")
    private BigDecimal subtotal;
}
