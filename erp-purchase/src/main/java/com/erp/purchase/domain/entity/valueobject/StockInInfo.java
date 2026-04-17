package com.erp.purchase.domain.entity.valueobject;

import lombok.Getter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 采购入库单信息值对象
 * <p>封装采购入库单的核心信息，包括入库单号、入库日期、供应商等</p>
 *
 * @author ERP Team
 */
@Getter
public final class StockInInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 入库单号
     */
    private final String stockInNo;

    /**
     * 入库日期
     */
    private final LocalDateTime stockInDate;

    /**
     * 供应商ID
     */
    private final Long supplierId;

    /**
     * 供应商名称（冗余字段）
     */
    private final String supplierName;

    /**
     * 采购订单ID
     */
    private final Long purchaseOrderId;

    /**
     * 采购订单编号（冗余字段）
     */
    private final String purchaseOrderNo;

    /**
     * 仓库ID
     */
    private final Long warehouseId;

    /**
     * 入库仓库名称（冗余字段）
     */
    private final String warehouseName;

    /**
     * 入库单状态
     */
    private final Integer status;

    /**
     * 总金额
     */
    private final BigDecimal totalAmount;

    /**
     * 备注
     */
    private final String remark;

    /**
     * 构造方法
     *
     * @param stockInNo       入库单号
     * @param stockInDate     入库日期
     * @param supplierId      供应商ID
     * @param supplierName    供应商名称
     * @param purchaseOrderId 采购订单ID
     * @param purchaseOrderNo 采购订单编号
     * @param warehouseId     仓库ID
     * @param warehouseName   入库仓库名称
     * @param status          入库单状态
     * @param totalAmount     总金额
     * @param remark          备注
     */
    public StockInInfo(String stockInNo, LocalDateTime stockInDate, Long supplierId, String supplierName,
                       Long purchaseOrderId, String purchaseOrderNo, Long warehouseId, String warehouseName,
                       Integer status, BigDecimal totalAmount, String remark) {
        this.stockInNo = stockInNo;
        this.stockInDate = stockInDate;
        this.supplierId = supplierId;
        this.supplierName = supplierName;
        this.purchaseOrderId = purchaseOrderId;
        this.purchaseOrderNo = purchaseOrderNo;
        this.warehouseId = warehouseId;
        this.warehouseName = warehouseName;
        this.status = status;
        this.totalAmount = totalAmount;
        this.remark = remark;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        StockInInfo stockInInfo = (StockInInfo) o;
        return Objects.equals(stockInNo, stockInInfo.stockInNo) &&
                Objects.equals(stockInDate, stockInInfo.stockInDate) &&
                Objects.equals(supplierId, stockInInfo.supplierId) &&
                Objects.equals(supplierName, stockInInfo.supplierName) &&
                Objects.equals(purchaseOrderId, stockInInfo.purchaseOrderId) &&
                Objects.equals(purchaseOrderNo, stockInInfo.purchaseOrderNo) &&
                Objects.equals(warehouseId, stockInInfo.warehouseId) &&
                Objects.equals(warehouseName, stockInInfo.warehouseName) &&
                Objects.equals(status, stockInInfo.status) &&
                Objects.equals(totalAmount, stockInInfo.totalAmount) &&
                Objects.equals(remark, stockInInfo.remark);
    }

    @Override
    public int hashCode() {
        return Objects.hash(stockInNo, stockInDate, supplierId, supplierName,
                purchaseOrderId, purchaseOrderNo, warehouseId, warehouseName, status, totalAmount, remark);
    }
}
