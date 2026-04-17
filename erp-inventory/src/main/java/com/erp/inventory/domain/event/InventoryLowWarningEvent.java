package com.erp.inventory.domain.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.io.Serializable;
import java.math.BigDecimal;

@Getter
public class InventoryLowWarningEvent extends ApplicationEvent implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Long materialId;
    private final Long tenantId;
    private final Long warehouseId;
    private final BigDecimal currentQuantity;
    private final BigDecimal safetyStock;

    public InventoryLowWarningEvent(Object source, Long materialId, Long tenantId, Long warehouseId,
                                    BigDecimal currentQuantity, BigDecimal safetyStock) {
        super(source);
        this.materialId = materialId;
        this.tenantId = tenantId;
        this.warehouseId = warehouseId;
        this.currentQuantity = currentQuantity;
        this.safetyStock = safetyStock;
    }
}
