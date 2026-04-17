package com.erp.finance.application.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 收款记录数据传输对象
 * <p>用于在表现层和应用层之间传输收款记录相关数据</p>
 *
 * @author ERP System
 * @since 1.0
 */
@Data
public class CollectionRecordDTO {
    /**
     * 主键ID
     */
    private Long id;

    /**
     * 收款编号
     */
    private String collectionNo;

    /**
     * 收款日期
     */
    private Date collectionDate;

    /**
     * 收款金额
     */
    private BigDecimal collectionAmount;

    /**
     * 收款方式
     */
    private String collectionMethod;

    /**
     * 备注
     */
    private String remark;

    /**
     * 关联的应收账款ID
     */
    private Long accountsReceivableId;
}
