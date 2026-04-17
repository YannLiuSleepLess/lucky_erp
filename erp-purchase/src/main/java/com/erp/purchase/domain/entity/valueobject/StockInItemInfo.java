package com.erp.purchase.domain.entity.valueobject;

import lombok.Getter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * 采购入库单明细信息值对象
 * <p>封装采购入库单明细的核心信息，包括物料ID、入库数量、单价等</p>
 *
 * @author ERP Team
 */
@Getter
public final class StockInItemInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 物料ID
     */
    private final Long materialId;

    /**
     * 入库数量
     */
    private final BigDecimal stockInQuantity;

    /**
     * 单价
     */
    private final BigDecimal unitPrice;

    /**
     * 小计金额
     */
    private final BigDecimal subtotal;

    /**
     * 批次号
     */
    private final String batchNo;

    /**
     * 构造方法
     *
     * @param materialId      物料ID
     * @param stockInQuantity 入库数量
     * @param unitPrice       单价
     * @param subtotal        小计金额
     * @param batchNo         批次号
     */
    public StockInItemInfo(Long materialId, BigDecimal stockInQuantity, BigDecimal unitPrice, BigDecimal subtotal, String batchNo) {
        this.materialId = materialId;
        this.stockInQuantity = stockInQuantity;
        this.unitPrice = unitPrice;
        this.subtotal = subtotal;
        this.batchNo = batchNo;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        StockInItemInfo that = (StockInItemInfo) o;
        return Objects.equals(materialId, that.materialId) &&
                Objects.equals(stockInQuantity, that.stockInQuantity) &&
                Objects.equals(unitPrice, that.unitPrice) &&
                Objects.equals(subtotal, that.subtotal) &&
                Objects.equals(batchNo, that.batchNo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(materialId, stockInQuantity, unitPrice, subtotal, batchNo);
    }
}
