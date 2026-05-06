package com.erp.purchase.domain.event;

import com.erp.common.event.BaseDomainEvent;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * 采购订单审核通过事件
 * <p>采购订单审核通过后发布，通知库存微服务创建入库计划，财务微服务创建应付账款</p>
 *
 * @author ERP Team
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseOrderAuditedEvent extends BaseDomainEvent {

    private static final long serialVersionUID = 1L;

    /**
     * 采购订单ID
     */
    private Long purchaseOrderId;

    /**
     * 采购订单编号
     */
    private String purchaseOrderNo;

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 供应商名称（冗余字段）
     */
    private String supplierName;

    /**
     * 订单总金额
     */
    private BigDecimal totalAmount;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 仓库名称（冗余字段）
     */
    private String warehouseName;

    /**
     * 订单明细
     */
    private List<OrderItem> items;

    public PurchaseOrderAuditedEvent(Long tenantId, Long purchaseOrderId, String purchaseOrderNo,
                                     Long supplierId, String supplierName, BigDecimal totalAmount,
                                     Long warehouseId, String warehouseName, List<OrderItem> items) {
        super(tenantId, "erp-purchase");
        this.purchaseOrderId = purchaseOrderId;
        this.purchaseOrderNo = purchaseOrderNo;
        this.supplierId = supplierId;
        this.supplierName = supplierName;
        this.totalAmount = totalAmount;
        this.warehouseId = warehouseId;
        this.warehouseName = warehouseName;
        this.items = items;
    }

    /**
     * 订单明细项
     */
    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderItem {
        private Long materialId;
        private BigDecimal quantity;
        private BigDecimal unitPrice;
        private BigDecimal subtotal;
        private String batchNo; // 批次号
    }
}
