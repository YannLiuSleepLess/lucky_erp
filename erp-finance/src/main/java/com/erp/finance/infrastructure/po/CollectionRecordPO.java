package com.erp.finance.infrastructure.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.erp.common.entity.BaseEntity;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 收款记录表
 * 对应数据库表：collection_record
 */
@Data
@TableName("collection_record")
public class CollectionRecordPO extends BaseEntity {
    /**
     * 收款编号
     */
    @TableField("collection_no")
    private String collectionNo;
    /**
     * 收款日期
     */
    @TableField("collection_date")
    private Date collectionDate;
    /**
     * 应收账款ID
     */
    @TableField("accounts_receivable_id")
    private Long accountsReceivableId;
    /**
     * 收款金额
     */
    @TableField("collection_amount")
    private BigDecimal collectionAmount;
    /**
     * 收款方式
     */
    @TableField("collection_method")
    private String collectionMethod;
    /**
     * 备注
     */
    @TableField("remark")
    private String remark;
}