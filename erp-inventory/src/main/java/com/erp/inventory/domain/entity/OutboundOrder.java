package com.erp.inventory.domain.entity;

import com.erp.inventory.domain.entity.valueobject.OutboundInfo;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class OutboundOrder implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long tenantId;
    private OutboundInfo outboundInfo;
    private List<OutboundOrderItem> items = new ArrayList<>();

    public OutboundOrder() {
    }

    public OutboundOrder(Long id, Long tenantId, OutboundInfo outboundInfo) {
        this.id = id;
        this.tenantId = tenantId;
        this.outboundInfo = outboundInfo;
    }

    public void addItem(OutboundOrderItem item) {
        this.items.add(item);
    }

    public void confirm() {
        if (outboundInfo != null) {
            this.outboundInfo = new OutboundInfo(
                    outboundInfo.getOutboundNo(),
                    outboundInfo.getOutboundDate(),
                    outboundInfo.getSaleOrderId(),
                    outboundInfo.getWarehouseId(),
                    outboundInfo.getTotalAmount(),
                    2,
                    outboundInfo.getRemark()
            );
        }
    }

    public void cancel() {
        if (outboundInfo != null) {
            this.outboundInfo = new OutboundInfo(
                    outboundInfo.getOutboundNo(),
                    outboundInfo.getOutboundDate(),
                    outboundInfo.getSaleOrderId(),
                    outboundInfo.getWarehouseId(),
                    outboundInfo.getTotalAmount(),
                    3,
                    outboundInfo.getRemark()
            );
        }
    }

    public boolean isConfirmable() {
        if (outboundInfo == null) {
            return false;
        }
        return outboundInfo.getStatus() == 1;
    }

    public void updateOutboundInfo(OutboundInfo newInfo) {
        this.outboundInfo = newInfo;
    }
}
