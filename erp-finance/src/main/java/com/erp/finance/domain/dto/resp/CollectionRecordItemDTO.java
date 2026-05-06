package com.erp.finance.domain.dto.resp;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * 收款记录分页响应项DTO
 * <p>用于返回收款记录分页查询的结果数据项，包含应收账款相关信息</p>
 *
 * @author ERP System
 * @since 1.0
 */
@Data
public class CollectionRecordItemDTO implements Serializable {
    private static final long serialVersionUID = 1L;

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
     * 应收账款ID
     */
    private Long accountsReceivableId;

    /**
     * 应收账款编号
     */
    private String receivableNo;

    /**
     * 客户ID
     */
    private Long customerId;

    /**
     * 客户名称
     */
    private String customerName;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
