package com.erp.inventory.domain.entity;

import com.erp.inventory.domain.entity.valueobject.InboundItemInfo;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
public class InboundOrderItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long inboundOrderId;
    private InboundItemInfo inboundItemInfo;

    public InboundOrderItem() {
    }

    public InboundOrderItem(Long id, Long inboundOrderId, InboundItemInfo inboundItemInfo) {
        this.id = id;
        this.inboundOrderId = inboundOrderId;
        this.inboundItemInfo = inboundItemInfo;
    }

    public void updateItemInfo(InboundItemInfo newInfo) {
        this.inboundItemInfo = newInfo;
    }
}
