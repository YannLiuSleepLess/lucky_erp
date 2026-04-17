package com.erp.purchase.domain.entity;

import com.erp.purchase.domain.entity.valueobject.StockInItemInfo;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 采购入库单明细实体
 * <p>表示采购入库单中的一个明细项</p>
 *
 * @author ERP Team
 */
@Getter
@Setter
public class StockInItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 入库单ID
     */
    private Long stockInId;

    /**
     * 入库明细信息值对象
     */
    private StockInItemInfo stockInItemInfo;

    /**
     * 默认构造方法
     */
    public StockInItem() {
    }

    /**
     * 构造方法
     *
     * @param id              主键ID
     * @param stockInId       入库单ID
     * @param stockInItemInfo 入库明细信息
     */
    public StockInItem(Long id, Long stockInId, StockInItemInfo stockInItemInfo) {
        this.id = id;
        this.stockInId = stockInId;
        this.stockInItemInfo = stockInItemInfo;
    }

    /**
     * 更新明细信息
     *
     * @param newInfo 新的明细信息
     */
    public void updateItemInfo(StockInItemInfo newInfo) {
        this.stockInItemInfo = newInfo;
    }
}
