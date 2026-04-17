package com.erp.inventory.domain.entity.valueobject;

import lombok.Getter;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

@Getter
public final class CheckInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String checkNo;
    private final LocalDateTime checkDate;
    private final Long warehouseId;
    private final Integer status;
    private final String remark;

    public CheckInfo(String checkNo, LocalDateTime checkDate, Long warehouseId, Integer status, String remark) {
        this.checkNo = checkNo;
        this.checkDate = checkDate;
        this.warehouseId = warehouseId;
        this.status = status;
        this.remark = remark;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CheckInfo that = (CheckInfo) o;
        return Objects.equals(checkNo, that.checkNo) &&
                Objects.equals(checkDate, that.checkDate) &&
                Objects.equals(warehouseId, that.warehouseId) &&
                Objects.equals(status, that.status) &&
                Objects.equals(remark, that.remark);
    }

    @Override
    public int hashCode() {
        return Objects.hash(checkNo, checkDate, warehouseId, status, remark);
    }
}
