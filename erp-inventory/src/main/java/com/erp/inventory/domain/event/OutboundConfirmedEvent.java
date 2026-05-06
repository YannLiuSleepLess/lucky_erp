package com.erp.inventory.domain.event;

import com.erp.common.event.BaseDomainEvent;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 出库单确认事件
 * <p>库存出库单确认后发布，通知销售微服务更新出库状态，财务微服务调整应收账款</p>
 *
 * @author ERP Team
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class OutboundConfirmedEvent extends BaseDomainEvent {

    private static final long serialVersionUID = 1L;

    /**
     * 出库单ID
     */
    private Long outboundOrderId;

    /**
     * 销售订单ID
     */
    private Long saleOrderId;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 出库时间
     */
    private LocalDateTime outboundTime;

    /**
     * 出库明细
     */
    private List<OutboundItem> items;

    public OutboundConfirmedEvent(Long tenantId, Long outboundOrderId, Long saleOrderId,
                                  Long warehouseId, LocalDateTime outboundTime, List<OutboundItem> items) {
        super(tenantId, "erp-inventory");
        this.outboundOrderId = outboundOrderId;
        this.saleOrderId = saleOrderId;
        this.warehouseId = warehouseId;
        this.outboundTime = outboundTime;
        this.items = items;
    }

    /**
     * 出库明细项
     */
    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OutboundItem {
        private Long materialId;
        private BigDecimal outboundQuantity;
        private BigDecimal unitPrice;
        private BigDecimal subtotal;
    }
}
