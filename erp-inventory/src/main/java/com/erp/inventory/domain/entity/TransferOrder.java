package com.erp.inventory.domain.entity;

import com.erp.inventory.domain.entity.valueobject.TransferInfo;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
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
            this.transferInfo = new TransferInfo(
                    transferInfo.getTransferNo(),
                    transferInfo.getTransferDate(),
                    transferInfo.getSourceWarehouseId(),
                    transferInfo.getTargetWarehouseId(),
                    2,
                    transferInfo.getRemark()
            );
        }
    }

    public void cancel() {
        if (transferInfo != null) {
            this.transferInfo = new TransferInfo(
                    transferInfo.getTransferNo(),
                    transferInfo.getTransferDate(),
                    transferInfo.getSourceWarehouseId(),
                    transferInfo.getTargetWarehouseId(),
                    3,
                    transferInfo.getRemark()
            );
        }
    }

    public boolean isConfirmable() {
        if (transferInfo == null) {
            return false;
        }
        return transferInfo.getStatus() == 1;
    }

    public boolean isValidTransfer() {
        if (transferInfo == null) {
            return false;
        }
        return !transferInfo.getSourceWarehouseId().equals(transferInfo.getTargetWarehouseId());
    }

    public void updateTransferInfo(TransferInfo newInfo) {
        this.transferInfo = newInfo;
    }
}
