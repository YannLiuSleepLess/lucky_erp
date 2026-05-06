package com.erp.purchase.domain.service;

import com.erp.purchase.domain.entity.PurchaseOrder;
import com.erp.purchase.domain.entity.StockIn;

/**
 * 采购入库单领域服务接口
 * <p>定义采购入库单相关的领域业务逻辑规范</p>
 *
 * @author ERP Team
 */
public interface StockInDomainService {

    /**
     * 根据采购订单创建采购入库单
     * <p>采购订单审核通过后，自动创建待确认状态的采购入库单</p>
     *
     * @param purchaseOrder 采购订单
     * @param warehouseId   目标仓库ID
     * @param warehouseName 仓库名称
     * @return 创建的采购入库单
     */
    StockIn createStockInFromPurchaseOrder(PurchaseOrder purchaseOrder, Long warehouseId, String warehouseName);
}
