package com.erp.finance.domain.entity.valueObject;

import lombok.Data;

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

    public ReceivableInfo() {
    }

    /**
     * 构造应收账款信息对象
     *
     * @param receivableNo      应收账款编号
     * @param saleOrderId       销售订单ID
     * @param customerId        客户ID
     * @param receivableAmount  应收金额
     * @param collectedAmount   已收金额
     * @param uncollectedAmount 未收金额
     * @param dueDate           到期日期
     * @param status            状态
     */
    public ReceivableInfo(String receivableNo, Long saleOrderId, Long customerId, BigDecimal receivableAmount, BigDecimal collectedAmount, BigDecimal uncollectedAmount, Date dueDate, Integer status) {
        this.receivableNo = receivableNo;
        this.saleOrderId = saleOrderId;
        this.customerId = customerId;
        this.receivableAmount = receivableAmount;
        this.collectedAmount = collectedAmount;
        this.uncollectedAmount = uncollectedAmount;
        this.dueDate = dueDate;
        this.status = status;
    }
}