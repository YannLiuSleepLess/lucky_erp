package com.erp.inventory.domain.entity;

import com.erp.inventory.constant.OutboundStatusConstant;
import com.erp.inventory.domain.entity.valueobject.OutboundInfo;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class OutboundOrder implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long tenantId;
    private LocalDateTime createTime;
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
            this.outboundInfo = OutboundInfo.builder()
                    .outboundNo(outboundInfo.getOutboundNo())
                    .outboundDate(LocalDateTime.now())  // 确认时记录出库时间
                    .saleOrderId(outboundInfo.getSaleOrderId())
                    .saleOrderNo(outboundInfo.getSaleOrderNo())
                    .warehouseId(outboundInfo.getWarehouseId())
                    .warehouseName(outboundInfo.getWarehouseName())
                    .totalAmount(outboundInfo.getTotalAmount())
                    .status(OutboundStatusConstant.STATUS_COMPLETED)
                    .remark(outboundInfo.getRemark())
                    .build();
        }
    }

    public void cancel() {
        if (outboundInfo != null) {
            this.outboundInfo = OutboundInfo.builder()
                    .outboundNo(outboundInfo.getOutboundNo())
                    .outboundDate(outboundInfo.getOutboundDate())
                    .saleOrderId(outboundInfo.getSaleOrderId())
                    .saleOrderNo(outboundInfo.getSaleOrderNo())
                    .warehouseId(outboundInfo.getWarehouseId())
                    .warehouseName(outboundInfo.getWarehouseName())
                    .totalAmount(outboundInfo.getTotalAmount())
                    .status(OutboundStatusConstant.STATUS_CANCELLED)
                    .remark(outboundInfo.getRemark())
                    .build();
        }
    }

    public boolean isConfirmable() {
        if (outboundInfo == null || outboundInfo.getStatus() == null) {
            return false;
        }
        return outboundInfo.getStatus() == OutboundStatusConstant.STATUS_PENDING;
    }

    public void updateOutboundInfo(OutboundInfo newInfo) {
        this.outboundInfo = newInfo;
    }
}
