package com.erp.inventory.domain.entity;

import com.erp.inventory.domain.entity.valueobject.TransferItemInfo;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
public class TransferOrderItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long transferOrderId;
    private TransferItemInfo transferItemInfo;

    public TransferOrderItem() {
    }

    public TransferOrderItem(Long id, Long transferOrderId, TransferItemInfo transferItemInfo) {
        this.id = id;
        this.transferOrderId = transferOrderId;
        this.transferItemInfo = transferItemInfo;
    }

    public void updateItemInfo(TransferItemInfo newInfo) {
        this.transferItemInfo = newInfo;
    }
}
