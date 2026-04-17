package com.erp.purchase.domain.entity;

import com.erp.purchase.constant.StockInStatusConstant;
import com.erp.purchase.domain.entity.valueobject.StockInInfo;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 采购入库单聚合根
 * <p>表示一个采购入库单，包含入库单信息和入库明细列表</p>
 *
 * @author ERP Team
 */
@Getter
@Setter
public class StockIn implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 租户ID
     */
    private Long tenantId;

    /**
     * 入库单信息值对象
     */
    private StockInInfo stockInInfo;

    /**
     * 入库明细列表
     */
    private List<StockInItem> items = new ArrayList<>();

    /**
     * 默认构造方法
     */
    public StockIn() {
    }

    /**
     * 构造方法
     *
     * @param id          主键ID
     * @param tenantId    租户ID
     * @param stockInInfo 入库单信息
     */
    public StockIn(Long id, Long tenantId, StockInInfo stockInInfo) {
        this.id = id;
        this.tenantId = tenantId;
        this.stockInInfo = stockInInfo;
    }

    /**
     * 添加入库明细
     *
     * @param item 入库明细
     */
    public void addItem(StockInItem item) {
        this.items.add(item);
    }

    /**
     * 确认入库
     * <p>将入库单状态更新为已确认</p>
     */
    public void confirm() {
        if (stockInInfo != null) {
            this.stockInInfo = new StockInInfo(
                    stockInInfo.getStockInNo(),
                    stockInInfo.getStockInDate(),
                    stockInInfo.getSupplierId(),
                    stockInInfo.getSupplierName(),
                    stockInInfo.getPurchaseOrderId(),
                    stockInInfo.getPurchaseOrderNo(),
                    stockInInfo.getWarehouseId(),
                    stockInInfo.getWarehouseName(),
                    StockInStatusConstant.STATUS_CONFIRMED,
                    stockInInfo.getTotalAmount(),
                    stockInInfo.getRemark()
            );
        }
    }

    /**
     * 完成入库
     * <p>将入库单状态更新为已完成</p>
     */
    public void complete() {
        if (stockInInfo != null) {
            this.stockInInfo = new StockInInfo(
                    stockInInfo.getStockInNo(),
                    stockInInfo.getStockInDate(),
                    stockInInfo.getSupplierId(),
                    stockInInfo.getSupplierName(),
                    stockInInfo.getPurchaseOrderId(),
                    stockInInfo.getPurchaseOrderNo(),
                    stockInInfo.getWarehouseId(),
                    stockInInfo.getWarehouseName(),
                    StockInStatusConstant.STATUS_COMPLETED,
                    stockInInfo.getTotalAmount(),
                    stockInInfo.getRemark()
            );
        }
    }

    /**
     * 取消入库
     * <p>将入库单状态更新为已取消</p>
     */
    public void cancel() {
        if (stockInInfo != null) {
            this.stockInInfo = new StockInInfo(
                    stockInInfo.getStockInNo(),
                    stockInInfo.getStockInDate(),
                    stockInInfo.getSupplierId(),
                    stockInInfo.getSupplierName(),
                    stockInInfo.getPurchaseOrderId(),
                    stockInInfo.getPurchaseOrderNo(),
                    stockInInfo.getWarehouseId(),
                    stockInInfo.getWarehouseName(),
                    StockInStatusConstant.STATUS_CANCELLED,
                    stockInInfo.getTotalAmount(),
                    stockInInfo.getRemark()
            );
        }
    }

    /**
     * 更新入库单信息
     *
     * @param newInfo 新的入库单信息
     */
    public void updateStockInInfo(StockInInfo newInfo) {
        this.stockInInfo = newInfo;
    }

    /**
     * 更新入库日期
     * <p>当库存确认入库时，填入实际的入库日期</p>
     *
     * @param stockInDate 入库日期
     */
    public void updateStockInDate(LocalDateTime stockInDate) {
        if (stockInInfo != null) {
            this.stockInInfo = new StockInInfo(
                    stockInInfo.getStockInNo(),
                    stockInDate,
                    stockInInfo.getSupplierId(),
                    stockInInfo.getSupplierName(),
                    stockInInfo.getPurchaseOrderId(),
                    stockInInfo.getPurchaseOrderNo(),
                    stockInInfo.getWarehouseId(),
                    stockInInfo.getWarehouseName(),
                    stockInInfo.getStatus(),
                    stockInInfo.getTotalAmount(),
                    stockInInfo.getRemark()
            );
        }
    }
}
