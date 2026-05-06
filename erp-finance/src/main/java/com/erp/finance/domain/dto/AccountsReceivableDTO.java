package com.erp.finance.domain.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * 应收账款数据传输对象
 * <p>用于在表现层和应用层之间传输应收账款相关数据</p>
 *
 * @author ERP System
 * @since 1.0
 */
@Data
public class AccountsReceivableDTO {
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

    /**
     * 收款记录列表
     */
    private List<CollectionRecordDTO> collectionRecords;
}
