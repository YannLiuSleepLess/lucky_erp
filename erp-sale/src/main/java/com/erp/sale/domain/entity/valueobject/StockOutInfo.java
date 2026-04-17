package com.erp.sale.domain.entity.valueobject;

import lombok.Getter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 销售出库单信息值对象
 * <p>封装销售出库单的核心业务属性，确保领域模型的完整性</p>
 *
 * @author ERP Team
 */
@Getter
public final class StockOutInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 出库单编号
     */
    private final String stockOutNo;

    /**
     * 出库日期
     */
    private final LocalDateTime stockOutDate;

    /**
     * 客户ID
     */
    private final Long customerId;

    /**
     * 销售订单ID
     */
    private final Long saleOrderId;

    /**
     * 仓库ID
     */
    private final Long warehouseId;

    /**
     * 出库单状态
     */
    private final Integer status;

    /**
     * 出库总金额
     */
    private final BigDecimal totalAmount;

    /**
     * 备注
     */
    private final String remark;

    public StockOutInfo(String stockOutNo, LocalDateTime stockOutDate, Long customerId,
                        Long saleOrderId, Long warehouseId, Integer status,
                        BigDecimal totalAmount, String remark) {
        this.stockOutNo = stockOutNo;
        this.stockOutDate = stockOutDate;
        this.customerId = customerId;
        this.saleOrderId = saleOrderId;
        this.warehouseId = warehouseId;
        this.status = status;
        this.totalAmount = totalAmount;
        this.remark = remark;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        StockOutInfo that = (StockOutInfo) o;
        return Objects.equals(stockOutNo, that.stockOutNo) &&
                Objects.equals(stockOutDate, that.stockOutDate) &&
                Objects.equals(customerId, that.customerId) &&
                Objects.equals(saleOrderId, that.saleOrderId) &&
                Objects.equals(warehouseId, that.warehouseId) &&
                Objects.equals(status, that.status) &&
                Objects.equals(totalAmount, that.totalAmount) &&
                Objects.equals(remark, that.remark);
    }

    @Override
    public int hashCode() {
        return Objects.hash(stockOutNo, stockOutDate, customerId, saleOrderId,
                warehouseId, status, totalAmount, remark);
    }
}
