package com.erp.inventory.domain.entity.valueobject;

import lombok.Getter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

@Getter
public final class CheckItemInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Long materialId;
    private final BigDecimal systemInventoryQuantity;
    private final BigDecimal actualInventoryQuantity;
    private final BigDecimal differenceQuantity;
    private final String differenceReason;
    private final String batchNo;
    private final String locationNo;

    public CheckItemInfo(Long materialId, BigDecimal systemInventoryQuantity, BigDecimal actualInventoryQuantity, BigDecimal differenceQuantity, String differenceReason, String batchNo, String locationNo) {
        this.materialId = materialId;
        this.systemInventoryQuantity = systemInventoryQuantity;
        this.actualInventoryQuantity = actualInventoryQuantity;
        this.differenceQuantity = differenceQuantity;
        this.differenceReason = differenceReason;
        this.batchNo = batchNo;
        this.locationNo = locationNo;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CheckItemInfo that = (CheckItemInfo) o;
        return Objects.equals(materialId, that.materialId) &&
                Objects.equals(systemInventoryQuantity, that.systemInventoryQuantity) &&
                Objects.equals(actualInventoryQuantity, that.actualInventoryQuantity) &&
                Objects.equals(differenceQuantity, that.differenceQuantity) &&
                Objects.equals(differenceReason, that.differenceReason) &&
                Objects.equals(batchNo, that.batchNo) &&
                Objects.equals(locationNo, that.locationNo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(materialId, systemInventoryQuantity, actualInventoryQuantity, differenceQuantity, differenceReason, batchNo, locationNo);
    }
}
