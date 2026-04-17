package com.erp.purchase.domain.entity.valueobject;

import lombok.Getter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 采购订单信息值对象
 * <p>封装采购订单的核心信息，包括订单号、采购日期、供应商等</p>
 *
 * @author ERP Team
 */
@Getter
public final class OrderInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 订单号
     */
    private final String orderNo;

    /**
     * 采购日期
     */
    private final LocalDateTime purchaseDate;

    /**
     * 供应商ID
     */
    private final Long supplierId;

    /**
     * 供应商名称（冗余字段）
     */
    private final String supplierName;

    /**
     * 订单状态
     */
    private final Integer status;

    /**
     * 总金额
     */
    private final BigDecimal totalAmount;

    /**
     * 备注
     */
    private final String remark;

    /**
     * 来源申请单ID(手动创建时为null)
     */
    private final Long sourceApplyId;

    /**
     * 构造方法
     *
     * @param orderNo       订单号
     * @param purchaseDate  采购日期
     * @param supplierId    供应商ID
     * @param supplierName  供应商名称
     * @param status        订单状态
     * @param totalAmount   总金额
     * @param remark        备注
     * @param sourceApplyId 来源申请单ID
     */
    public OrderInfo(String orderNo, LocalDateTime purchaseDate, Long supplierId, String supplierName, Integer status, BigDecimal totalAmount, String remark, Long sourceApplyId) {
        this.orderNo = orderNo;
        this.purchaseDate = purchaseDate;
        this.supplierId = supplierId;
        this.supplierName = supplierName;
        this.status = status;
        this.totalAmount = totalAmount;
        this.remark = remark;
        this.sourceApplyId = sourceApplyId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OrderInfo orderInfo = (OrderInfo) o;
        return Objects.equals(orderNo, orderInfo.orderNo) &&
                Objects.equals(purchaseDate, orderInfo.purchaseDate) &&
                Objects.equals(supplierId, orderInfo.supplierId) &&
                Objects.equals(supplierName, orderInfo.supplierName) &&
                Objects.equals(status, orderInfo.status) &&
                Objects.equals(totalAmount, orderInfo.totalAmount) &&
                Objects.equals(remark, orderInfo.remark) &&
                Objects.equals(sourceApplyId, orderInfo.sourceApplyId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(orderNo, purchaseDate, supplierId, supplierName, status, totalAmount, remark, sourceApplyId);
    }
}
