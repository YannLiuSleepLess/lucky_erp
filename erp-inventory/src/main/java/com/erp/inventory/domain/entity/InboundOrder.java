package com.erp.inventory.domain.entity;

import com.erp.inventory.domain.entity.valueobject.InboundInfo;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class InboundOrder implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long tenantId;
    private InboundInfo inboundInfo;
    private List<InboundOrderItem> items = new ArrayList<>();

    public InboundOrder() {
    }

    public InboundOrder(Long id, Long tenantId, InboundInfo inboundInfo) {
        this.id = id;
        this.tenantId = tenantId;
        this.inboundInfo = inboundInfo;
    }

    public void addItem(InboundOrderItem item) {
        this.items.add(item);
    }

    public void confirm() {
        if (inboundInfo != null) {
            this.inboundInfo = new InboundInfo(
                    inboundInfo.getInboundNo(),
                    LocalDateTime.now(), // 确认入库时填入入库日期
                    inboundInfo.getPurchaseOrderId(),
                    inboundInfo.getPurchaseOrderNo(),
                    inboundInfo.getWarehouseId(),
                    inboundInfo.getWarehouseName(),
                    inboundInfo.getTotalAmount(),
                    2,
                    inboundInfo.getRemark()
            );
        }
    }

    public void cancel() {
        if (inboundInfo != null) {
            this.inboundInfo = new InboundInfo(
                    inboundInfo.getInboundNo(),
                    inboundInfo.getInboundDate(),
                    inboundInfo.getPurchaseOrderId(),
                    inboundInfo.getPurchaseOrderNo(),
                    inboundInfo.getWarehouseId(),
                    inboundInfo.getWarehouseName(),
                    inboundInfo.getTotalAmount(),
                    3,
                    inboundInfo.getRemark()
            );
        }
    }

    public boolean isConfirmable() {
        if (inboundInfo == null) {
            return false;
        }
        return inboundInfo.getStatus() == 1;
    }

    public void updateInboundInfo(InboundInfo newInfo) {
        this.inboundInfo = newInfo;
    }
}
