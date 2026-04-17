package com.erp.inventory.domain.entity;

import com.erp.inventory.domain.entity.valueobject.OutboundItemInfo;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
public class OutboundOrderItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long outboundOrderId;
    private OutboundItemInfo outboundItemInfo;

    public OutboundOrderItem() {
    }

    public OutboundOrderItem(Long id, Long outboundOrderId, OutboundItemInfo outboundItemInfo) {
        this.id = id;
        this.outboundOrderId = outboundOrderId;
        this.outboundItemInfo = outboundItemInfo;
    }

    public void updateItemInfo(OutboundItemInfo newInfo) {
        this.outboundItemInfo = newInfo;
    }
}
