package com.erp.inventory.domain.entity.valueobject;

import lombok.Getter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

@Getter
public final class InboundItemInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Long materialId;
    private final BigDecimal inboundQuantity;
    private final BigDecimal actualUnitPrice;
    private final BigDecimal subtotal;
    private final String batchNo;
    private final String locationNo;

    public InboundItemInfo(Long materialId, BigDecimal inboundQuantity, BigDecimal actualUnitPrice, BigDecimal subtotal, String batchNo, String locationNo) {
        this.materialId = materialId;
        this.inboundQuantity = inboundQuantity;
        this.actualUnitPrice = actualUnitPrice;
        this.subtotal = subtotal;
        this.batchNo = batchNo;
        this.locationNo = locationNo;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        InboundItemInfo that = (InboundItemInfo) o;
        return Objects.equals(materialId, that.materialId) &&
                Objects.equals(inboundQuantity, that.inboundQuantity) &&
                Objects.equals(actualUnitPrice, that.actualUnitPrice) &&
                Objects.equals(subtotal, that.subtotal) &&
                Objects.equals(batchNo, that.batchNo) &&
                Objects.equals(locationNo, that.locationNo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(materialId, inboundQuantity, actualUnitPrice, subtotal, batchNo, locationNo);
    }
}
