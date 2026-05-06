package com.erp.inventory.domain.entity;

import com.erp.inventory.constant.TransferStatusConstant;
import com.erp.inventory.domain.entity.valueobject.TransferInfo;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class TransferOrder implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long tenantId;
    private TransferInfo transferInfo;
    private List<TransferOrderItem> items = new ArrayList<>();

    public TransferOrder() {
    }

    public TransferOrder(Long id, Long tenantId, TransferInfo transferInfo) {
        this.id = id;
        this.tenantId = tenantId;
        this.transferInfo = transferInfo;
    }

    public void addItem(TransferOrderItem item) {
        this.items.add(item);
    }

    public void confirm() {
        if (transferInfo != null) {
            this.transferInfo = TransferInfo.builder()
                    .transferNo(transferInfo.getTransferNo())
                    .transferDate(LocalDateTime.now())  // 确认时记录调拨时间
                    .sourceWarehouseId(transferInfo.getSourceWarehouseId())
                    .targetWarehouseId(transferInfo.getTargetWarehouseId())
                    .status(TransferStatusConstant.STATUS_COMPLETED)
                    .remark(transferInfo.getRemark())
                    .build();
        }
    }

    public void cancel() {
        if (transferInfo != null) {
            this.transferInfo = TransferInfo.builder()
                    .transferNo(transferInfo.getTransferNo())
                    .transferDate(transferInfo.getTransferDate())
                    .sourceWarehouseId(transferInfo.getSourceWarehouseId())
                    .targetWarehouseId(transferInfo.getTargetWarehouseId())
                    .status(TransferStatusConstant.STATUS_CANCELLED)
                    .remark(transferInfo.getRemark())
                    .build();
        }
    }

    public boolean isConfirmable() {
        if (transferInfo == null || transferInfo.getStatus() == null) {
            return false;
        }
        return transferInfo.getStatus() == TransferStatusConstant.STATUS_PENDING;
    }

    public boolean isValidTransfer() {
        if (transferInfo == null || transferInfo.getSourceWarehouseId() == null) {
            return false;
        }
        return !transferInfo.getSourceWarehouseId().equals(transferInfo.getTargetWarehouseId());
    }

    public void updateTransferInfo(TransferInfo newInfo) {
        this.transferInfo = newInfo;
    }
}
