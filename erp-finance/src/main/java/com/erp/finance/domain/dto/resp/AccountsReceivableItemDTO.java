package com.erp.finance.domain.dto.resp;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * 应收账款分页响应项DTO
 * <p>用于返回应收账款分页查询的结果数据项</p>
 *
 * @author ERP System
 * @since 1.0
 */
@Data
public class AccountsReceivableItemDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 应收账款编号
     */
    private String receivableNo;

    /**
     * 销售订单ID
     */
    private Long saleOrderId;

    /**
     * 销售订单编号（冗余字段）
     */
    private String saleOrderNo;

    /**
     * 客户ID
     */
    private Long customerId;

    /**
     * 客户名称（冗余字段）
     */
    private String customerName;

    /**
     * 应收金额
     */
    private BigDecimal receivableAmount;

    /**
     * 已收金额
     */
    private BigDecimal collectedAmount;

    /**
     * 未收金额
     */
    private BigDecimal uncollectedAmount;

    /**
     * 到期日期
     */
    private Date dueDate;

    /**
     * 状态：1-未收款，2-部分收款，3-已收款
     */
    private Integer status;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
