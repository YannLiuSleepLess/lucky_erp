package com.erp.inventory.domain.entity.valueobject;

import lombok.Getter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

@Getter
public final class OutboundInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String outboundNo;
    private final LocalDateTime outboundDate;
    private final Long saleOrderId;
    private final Long warehouseId;
    private final BigDecimal totalAmount;
    private final Integer status;
    private final String remark;

    public OutboundInfo(String outboundNo, LocalDateTime outboundDate, Long saleOrderId, Long warehouseId, BigDecimal totalAmount, Integer status, String remark) {
        this.outboundNo = outboundNo;
        this.outboundDate = outboundDate;
        this.saleOrderId = saleOrderId;
        this.warehouseId = warehouseId;
        this.totalAmount = totalAmount;
        this.status = status;
        this.remark = remark;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OutboundInfo that = (OutboundInfo) o;
        return Objects.equals(outboundNo, that.outboundNo) &&
                Objects.equals(outboundDate, that.outboundDate) &&
                Objects.equals(saleOrderId, that.saleOrderId) &&
                Objects.equals(warehouseId, that.warehouseId) &&
                Objects.equals(totalAmount, that.totalAmount) &&
                Objects.equals(status, that.status) &&
                Objects.equals(remark, that.remark);
    }

    @Override
    public int hashCode() {
        return Objects.hash(outboundNo, outboundDate, saleOrderId, warehouseId, totalAmount, status, remark);
    }
}
