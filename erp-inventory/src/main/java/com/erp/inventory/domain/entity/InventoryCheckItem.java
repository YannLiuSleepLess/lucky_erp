package com.erp.inventory.domain.entity;

import com.erp.inventory.domain.entity.valueobject.CheckItemInfo;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;

@Getter
@Setter
public class InventoryCheckItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long inventoryCheckId;
    private CheckItemInfo checkItemInfo;

    public InventoryCheckItem() {
    }

    public InventoryCheckItem(Long id, Long inventoryCheckId, CheckItemInfo checkItemInfo) {
        this.id = id;
        this.inventoryCheckId = inventoryCheckId;
        this.checkItemInfo = checkItemInfo;
    }

    public void updateItemInfo(CheckItemInfo newInfo) {
        this.checkItemInfo = newInfo;
    }

    public boolean hasDiff() {
        if (checkItemInfo == null || checkItemInfo.getDifferenceQuantity() == null) {
            return false;
        }
        return checkItemInfo.getDifferenceQuantity().compareTo(BigDecimal.ZERO) != 0;
    }
}
