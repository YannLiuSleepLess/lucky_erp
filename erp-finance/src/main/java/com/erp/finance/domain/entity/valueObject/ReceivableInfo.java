package com.erp.finance.domain.entity.valueObject;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 应收账款信息值对象
 * <p>封装应收账款的核心业务数据，包括应收编号、金额、到期日期等</p>
 *
 * @author ERP System
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReceivableInfo {
    /**
     * 应收账款编号
     */
    private String receivableNo;

    /**
     * 销售订单ID
     */
    private Long saleOrderId;

    /**
     * 客户ID
     */
    private Long customerId;

    /**
     * 客户名称（冗余字段）
     */
    private String customerName;

    /**
     * 销售订单编号（冗余字段）
     */
    private String saleOrderNo;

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


}
