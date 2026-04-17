package com.erp.inventory.domain.entity.valueobject;

import lombok.Getter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

@Getter
public final class InboundInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String inboundNo;
    private final LocalDateTime inboundDate;
    private final Long purchaseOrderId;
    private final String purchaseOrderNo;
    private final Long warehouseId;
    private final String warehouseName;
    private final BigDecimal totalAmount;
    private final Integer status;
    private final String remark;

    public InboundInfo(String inboundNo, LocalDateTime inboundDate, Long purchaseOrderId, String purchaseOrderNo,
                       Long warehouseId, String warehouseName,
                       BigDecimal totalAmount, Integer status, String remark) {
        this.inboundNo = inboundNo;
        this.inboundDate = inboundDate;
        this.purchaseOrderId = purchaseOrderId;
        this.purchaseOrderNo = purchaseOrderNo;
        this.warehouseId = warehouseId;
        this.warehouseName = warehouseName;
        this.totalAmount = totalAmount;
        this.status = status;
        this.remark = remark;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        InboundInfo that = (InboundInfo) o;
        return Objects.equals(inboundNo, that.inboundNo) &&
                Objects.equals(inboundDate, that.inboundDate) &&
                Objects.equals(purchaseOrderId, that.purchaseOrderId) &&
                Objects.equals(purchaseOrderNo, that.purchaseOrderNo) &&
                Objects.equals(warehouseId, that.warehouseId) &&
                Objects.equals(warehouseName, that.warehouseName) &&
                Objects.equals(totalAmount, that.totalAmount) &&
                Objects.equals(status, that.status) &&
                Objects.equals(remark, that.remark);
    }

    @Override
    public int hashCode() {
        return Objects.hash(inboundNo, inboundDate, purchaseOrderId, purchaseOrderNo,
                warehouseId, warehouseName, totalAmount, status, remark);
    }
}
