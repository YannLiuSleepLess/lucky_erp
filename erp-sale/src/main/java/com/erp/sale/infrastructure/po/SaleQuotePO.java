package com.erp.sale.infrastructure.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.erp.common.entity.BaseEntity;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 销售报价单持久化对象
 * <p>对应数据库表sale_quote，用于销售报价数据的持久化存储</p>
 *
 * @author ERP Team
 */
@Data
@TableName("sale_quote")
public class SaleQuotePO extends BaseEntity {
    /**
     * 报价单编号
     */
    @TableField("quote_no")
    private String quoteNo;

    /**
     * 报价日期
     */
    @TableField("quote_date")
    private LocalDateTime quoteDate;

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
     * 报价单状态：0-草稿，1-已转订单，2-已取消
     */
    @TableField("status")
    private Integer status;

    /**
     * 有效期
     */
    @TableField("validity_period")
    private LocalDateTime validityPeriod;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;
}
