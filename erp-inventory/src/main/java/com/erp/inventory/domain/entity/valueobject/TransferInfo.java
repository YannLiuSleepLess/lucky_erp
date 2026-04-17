package com.erp.inventory.domain.entity.valueobject;

import lombok.Getter;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

@Getter
public final class TransferInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String transferNo;
    private final LocalDateTime transferDate;
    private final Long sourceWarehouseId;
    private final Long targetWarehouseId;
    private final Integer status;
    private final String remark;

    public TransferInfo(String transferNo, LocalDateTime transferDate, Long sourceWarehouseId, Long targetWarehouseId, Integer status, String remark) {
        this.transferNo = transferNo;
        this.transferDate = transferDate;
        this.sourceWarehouseId = sourceWarehouseId;
        this.targetWarehouseId = targetWarehouseId;
        this.status = status;
        this.remark = remark;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TransferInfo that = (TransferInfo) o;
        return Objects.equals(transferNo, that.transferNo) &&
                Objects.equals(transferDate, that.transferDate) &&
                Objects.equals(sourceWarehouseId, that.sourceWarehouseId) &&
                Objects.equals(targetWarehouseId, that.targetWarehouseId) &&
                Objects.equals(status, that.status) &&
                Objects.equals(remark, that.remark);
    }

    @Override
    public int hashCode() {
        return Objects.hash(transferNo, transferDate, sourceWarehouseId, targetWarehouseId, status, remark);
    }
}
