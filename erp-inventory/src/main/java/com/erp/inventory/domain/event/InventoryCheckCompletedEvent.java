package com.erp.inventory.domain.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.io.Serializable;

@Getter
public class InventoryCheckCompletedEvent extends ApplicationEvent implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Long inventoryCheckId;
    private final Long tenantId;
    private final Long warehouseId;

    public InventoryCheckCompletedEvent(Object source, Long inventoryCheckId, Long tenantId, Long warehouseId) {
        super(source);
        this.inventoryCheckId = inventoryCheckId;
        this.tenantId = tenantId;
        this.warehouseId = warehouseId;
    }
}
