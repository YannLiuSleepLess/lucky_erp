package com.erp.inventory.domain.event;

import com.erp.common.event.BaseDomainEvent;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * 入库单确认事件
 * <p>库存入库单确认后发布，通知采购微服务更新入库状态，财务微服务确认应付账款</p>
 *
 * @author ERP Team
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class InboundConfirmedEvent extends BaseDomainEvent {

    private static final long serialVersionUID = 1L;

    /**
     * 入库单ID
     */
    private Long inboundOrderId;

    /**
     * 采购订单ID
     */
    private Long purchaseOrderId;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 入库明细
     */
    private List<InboundItem> items;

    /**
     * 入库明细项
     */
    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InboundItem {
        private Long materialId;
        private BigDecimal inboundQuantity;
        private BigDecimal actualUnitPrice;
        private BigDecimal subtotal;
    }

    public InboundConfirmedEvent(Long tenantId, Long inboundOrderId, Long purchaseOrderId,
                                 Long warehouseId, List<InboundItem> items) {
        super(tenantId, "erp-inventory");
        this.inboundOrderId = inboundOrderId;
        this.purchaseOrderId = purchaseOrderId;
        this.warehouseId = warehouseId;
        this.items = items;
    }
}
