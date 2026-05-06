package com.erp.inventory.domain.entity;

import com.erp.inventory.constant.InboundStatusConstant;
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
    private LocalDateTime createTime;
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
            this.inboundInfo = InboundInfo.builder()
                    .inboundNo(inboundInfo.getInboundNo())
                    .inboundDate(LocalDateTime.now())  // 确认时记录入库时间
                    .purchaseOrderId(inboundInfo.getPurchaseOrderId())
                    .purchaseOrderNo(inboundInfo.getPurchaseOrderNo())
                    .warehouseId(inboundInfo.getWarehouseId())
                    .warehouseName(inboundInfo.getWarehouseName())
                    .totalAmount(inboundInfo.getTotalAmount())
                    .status(InboundStatusConstant.STATUS_COMPLETED)
                    .remark(inboundInfo.getRemark())
                    .build();
        }
    }

    public void cancel() {
        if (inboundInfo != null) {
            this.inboundInfo = InboundInfo.builder()
                    .inboundNo(inboundInfo.getInboundNo())
                    .inboundDate(inboundInfo.getInboundDate())
                    .purchaseOrderId(inboundInfo.getPurchaseOrderId())
                    .purchaseOrderNo(inboundInfo.getPurchaseOrderNo())
                    .warehouseId(inboundInfo.getWarehouseId())
                    .warehouseName(inboundInfo.getWarehouseName())
                    .totalAmount(inboundInfo.getTotalAmount())
                    .status(InboundStatusConstant.STATUS_CANCELLED)
                    .remark(inboundInfo.getRemark())
                    .build();
        }
    }

    public boolean isConfirmable() {
        if (inboundInfo == null) {
            return false;
        }
        return inboundInfo.getStatus() == InboundStatusConstant.STATUS_PENDING;
    }

    public void updateInboundInfo(InboundInfo newInfo) {
        this.inboundInfo = newInfo;
    }
}
