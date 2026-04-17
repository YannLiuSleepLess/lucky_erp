package com.erp.inventory.domain.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.io.Serializable;

@Getter
public class OutboundConfirmedEvent extends ApplicationEvent implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Long outboundOrderId;
    private final Long tenantId;
    private final Long saleOrderId;
    private final Long warehouseId;

    public OutboundConfirmedEvent(Object source, Long outboundOrderId, Long tenantId, Long saleOrderId, Long warehouseId) {
        super(source);
        this.outboundOrderId = outboundOrderId;
        this.tenantId = tenantId;
        this.saleOrderId = saleOrderId;
        this.warehouseId = warehouseId;
    }
}
