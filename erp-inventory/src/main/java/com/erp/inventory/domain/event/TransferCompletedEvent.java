package com.erp.inventory.domain.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.io.Serializable;

@Getter
public class TransferCompletedEvent extends ApplicationEvent implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Long transferOrderId;
    private final Long tenantId;
    private final Long sourceWarehouseId;
    private final Long targetWarehouseId;

    public TransferCompletedEvent(Object source, Long transferOrderId, Long tenantId, Long sourceWarehouseId, Long targetWarehouseId) {
        super(source);
        this.transferOrderId = transferOrderId;
        this.tenantId = tenantId;
        this.sourceWarehouseId = sourceWarehouseId;
        this.targetWarehouseId = targetWarehouseId;
    }
}
