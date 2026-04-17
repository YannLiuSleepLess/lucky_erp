package com.erp.purchase.domain.entity;

import com.erp.purchase.domain.entity.valueobject.ApplyItemInfo;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 采购申请明细实体
 * <p>表示采购申请中的一个明细项</p>
 *
 * @author ERP Team
 */
@Getter
@Setter
public class PurchaseApplyItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 采购申请ID
     */
    private Long purchaseApplyId;

    /**
     * 申请明细信息值对象
     */
    private ApplyItemInfo applyItemInfo;

    /**
     * 默认构造方法
     */
    public PurchaseApplyItem() {
    }

    /**
     * 构造方法
     *
     * @param id              主键ID
     * @param purchaseApplyId 采购申请ID
     * @param applyItemInfo   申请明细信息
     */
    public PurchaseApplyItem(Long id, Long purchaseApplyId, ApplyItemInfo applyItemInfo) {
        this.id = id;
        this.purchaseApplyId = purchaseApplyId;
        this.applyItemInfo = applyItemInfo;
    }

    /**
     * 更新明细信息
     *
     * @param newInfo 新的明细信息
     */
    public void updateItemInfo(ApplyItemInfo newInfo) {
        this.applyItemInfo = newInfo;
    }
}
