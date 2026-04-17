package com.erp.purchase.domain.entity.valueobject;

import lombok.Getter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * 采购订单明细信息值对象
 * <p>封装采购订单明细的核心信息，包括物料ID、数量、单价等</p>
 *
 * @author ERP Team
 */
@Getter
public final class OrderItemInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 物料ID
     */
    private final Long materialId;

    /**
     * 数量
     */
    private final BigDecimal quantity;

    /**
     * 单价
     */
    private final BigDecimal unitPrice;

    /**
     * 小计金额
     */
    private final BigDecimal subtotal;

    /**
     * 构造方法
     *
     * @param materialId 物料ID
     * @param quantity   数量
     * @param unitPrice  单价
     * @param subtotal   小计金额
     */
    public OrderItemInfo(Long materialId, BigDecimal quantity, BigDecimal unitPrice, BigDecimal subtotal) {
        this.materialId = materialId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.subtotal = subtotal;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OrderItemInfo that = (OrderItemInfo) o;
        return Objects.equals(materialId, that.materialId) &&
                Objects.equals(quantity, that.quantity) &&
                Objects.equals(unitPrice, that.unitPrice) &&
                Objects.equals(subtotal, that.subtotal);
    }

    @Override
    public int hashCode() {
        return Objects.hash(materialId, quantity, unitPrice, subtotal);
    }
}
