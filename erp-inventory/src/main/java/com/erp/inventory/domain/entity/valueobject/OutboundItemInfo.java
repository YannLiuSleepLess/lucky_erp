package com.erp.inventory.domain.entity.valueobject;

import lombok.Getter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

@Getter
public final class OutboundItemInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Long materialId;
    private final BigDecimal outboundQuantity;
    private final BigDecimal unitPrice;
    private final BigDecimal subtotal;
    private final String batchNo;
    private final String locationNo;

    public OutboundItemInfo(Long materialId, BigDecimal outboundQuantity, BigDecimal unitPrice, BigDecimal subtotal, String batchNo, String locationNo) {
        this.materialId = materialId;
        this.outboundQuantity = outboundQuantity;
        this.unitPrice = unitPrice;
        this.subtotal = subtotal;
        this.batchNo = batchNo;
        this.locationNo = locationNo;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OutboundItemInfo that = (OutboundItemInfo) o;
        return Objects.equals(materialId, that.materialId) &&
                Objects.equals(outboundQuantity, that.outboundQuantity) &&
                Objects.equals(unitPrice, that.unitPrice) &&
                Objects.equals(subtotal, that.subtotal) &&
                Objects.equals(batchNo, that.batchNo) &&
                Objects.equals(locationNo, that.locationNo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(materialId, outboundQuantity, unitPrice, subtotal, batchNo, locationNo);
    }
}
