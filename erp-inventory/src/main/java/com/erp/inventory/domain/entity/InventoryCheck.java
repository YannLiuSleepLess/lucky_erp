package com.erp.inventory.domain.entity;

import com.erp.inventory.constant.InventoryCheckStatusConstant;
import com.erp.inventory.domain.entity.valueobject.CheckInfo;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;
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
            this.checkInfo = CheckInfo.builder()
                    .checkNo(checkInfo.getCheckNo())
                    .checkDate(LocalDateTime.now())  // 确认时记录盘点时间
                    .warehouseId(checkInfo.getWarehouseId())
                    .status(InventoryCheckStatusConstant.STATUS_CONFIRMED)
                    .remark(checkInfo.getRemark())
                    .build();
        }
    }

    public void cancel() {
        if (checkInfo != null) {
            this.checkInfo = CheckInfo.builder()
                    .checkNo(checkInfo.getCheckNo())
                    .checkDate(checkInfo.getCheckDate())
                    .warehouseId(checkInfo.getWarehouseId())
                    .status(InventoryCheckStatusConstant.STATUS_CANCELLED)
                    .remark(checkInfo.getRemark())
                    .build();
        }
    }

    public boolean isConfirmable() {
        if (checkInfo == null || checkInfo.getStatus() == null) {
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
