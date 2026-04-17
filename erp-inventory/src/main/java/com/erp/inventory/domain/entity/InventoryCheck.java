package com.erp.inventory.domain.entity;

import com.erp.inventory.constant.InventoryCheckStatusConstant;
import com.erp.inventory.domain.entity.valueobject.CheckInfo;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class InventoryCheck implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long tenantId;
    private CheckInfo checkInfo;
    private List<InventoryCheckItem> items = new ArrayList<>();

    public InventoryCheck() {
    }

    public InventoryCheck(Long id, Long tenantId, CheckInfo checkInfo) {
        this.id = id;
        this.tenantId = tenantId;
        this.checkInfo = checkInfo;
    }

    public void addItem(InventoryCheckItem item) {
        this.items.add(item);
    }

    public void confirm() {
        if (checkInfo != null) {
            this.checkInfo = new CheckInfo(
                    checkInfo.getCheckNo(),
                    checkInfo.getCheckDate(),
                    checkInfo.getWarehouseId(),
                    InventoryCheckStatusConstant.STATUS_CONFIRMED,
                    checkInfo.getRemark()
            );
        }
    }

    public void cancel() {
        if (checkInfo != null) {
            this.checkInfo = new CheckInfo(
                    checkInfo.getCheckNo(),
                    checkInfo.getCheckDate(),
                    checkInfo.getWarehouseId(),
                    InventoryCheckStatusConstant.STATUS_CANCELLED,
                    checkInfo.getRemark()
            );
        }
    }

    public boolean isConfirmable() {
        if (checkInfo == null) {
            return false;
        }
        return checkInfo.getStatus() == InventoryCheckStatusConstant.STATUS_PENDING;
    }

    public boolean hasAnyDiff() {
        return items.stream().anyMatch(InventoryCheckItem::hasDiff);
    }

    public List<InventoryCheckItem> getDiffItems() {
        List<InventoryCheckItem> diffItems = new ArrayList<>();
        for (InventoryCheckItem item : items) {
            if (item.hasDiff()) {
                diffItems.add(item);
            }
        }
        return diffItems;
    }

    public void updateCheckInfo(CheckInfo newInfo) {
        this.checkInfo = newInfo;
    }
}
