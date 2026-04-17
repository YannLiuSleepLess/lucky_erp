package com.erp.inventory.domain.entity.valueobject;

import lombok.Getter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

@Getter
public final class TransferItemInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Long materialId;
    private final BigDecimal transferQuantity;
    private final String batchNo;
    private final String locationNo;

    public TransferItemInfo(Long materialId, BigDecimal transferQuantity, String batchNo, String locationNo) {
        this.materialId = materialId;
        this.transferQuantity = transferQuantity;
        this.batchNo = batchNo;
        this.locationNo = locationNo;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TransferItemInfo that = (TransferItemInfo) o;
        return Objects.equals(materialId, that.materialId) &&
                Objects.equals(transferQuantity, that.transferQuantity) &&
                Objects.equals(batchNo, that.batchNo) &&
                Objects.equals(locationNo, that.locationNo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(materialId, transferQuantity, batchNo, locationNo);
    }
}
