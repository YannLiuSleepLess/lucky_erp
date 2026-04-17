package com.erp.sale.domain.entity.valueobject;

import lombok.Getter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 销售订单信息值对象
 * <p>封装销售订单的核心业务属性，确保领域模型的完整性</p>
 *
 * @author ERP Team
 */
@Getter
public final class SaleOrderInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 订单编号
     */
    private final String orderNo;

    /**
     * 销售日期
     */
    private final LocalDateTime saleDate;

    /**
     * 客户ID
     */
    private final Long customerId;

    /**
     * 订单总金额
     */
    private final BigDecimal totalAmount;

    /**
     * 订单状态
     */
    private final Integer status;

    /**
     * 备注
     */
    private final String remark;

    public SaleOrderInfo(String orderNo, LocalDateTime saleDate, Long customerId,
                         BigDecimal totalAmount, Integer status, String remark) {
        this.orderNo = orderNo;
        this.saleDate = saleDate;
        this.customerId = customerId;
        this.totalAmount = totalAmount;
        this.status = status;
        this.remark = remark;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SaleOrderInfo that = (SaleOrderInfo) o;
        return Objects.equals(orderNo, that.orderNo) &&
                Objects.equals(saleDate, that.saleDate) &&
                Objects.equals(customerId, that.customerId) &&
                Objects.equals(totalAmount, that.totalAmount) &&
                Objects.equals(status, that.status) &&
                Objects.equals(remark, that.remark);
    }

    @Override
    public int hashCode() {
        return Objects.hash(orderNo, saleDate, customerId, totalAmount, status, remark);
    }
}
