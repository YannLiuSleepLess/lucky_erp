package com.erp.purchase.domain.service.impl;

import com.erp.common.utils.BusinessNoGenerator;
import com.erp.purchase.constant.StockInStatusConstant;
import com.erp.purchase.domain.entity.PurchaseOrder;
import com.erp.purchase.domain.entity.PurchaseOrderItem;
import com.erp.purchase.domain.entity.StockIn;
import com.erp.purchase.domain.entity.StockInItem;
import com.erp.purchase.domain.entity.valueobject.StockInInfo;
import com.erp.purchase.domain.entity.valueobject.StockInItemInfo;
import com.erp.purchase.domain.service.StockInDomainService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 采购入库单领域服务实现
 * <p>封装采购入库单创建的业务逻辑，包括单号生成、明细转换等</p>
 *
 * @author ERP Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StockInDomainServiceImpl implements StockInDomainService {

    private final BusinessNoGenerator businessNoGenerator;

    @Override
    public StockIn createStockInFromPurchaseOrder(PurchaseOrder purchaseOrder, Long warehouseId, String warehouseName) {
        // 生成入库单号
        String stockInNo = businessNoGenerator.generateStockInNo();

        // 构建入库单信息值对象(状态:1-待确认)
        // 注意：入库日期留空，待库存确认入库时才填入
        StockInInfo stockInInfo = new StockInInfo(
                stockInNo,
                null, // 入库日期留空，待库存确认时填入
                purchaseOrder.getOrderInfo().getSupplierId(),
                purchaseOrder.getOrderInfo().getSupplierName(),
                purchaseOrder.getId(),
                purchaseOrder.getOrderInfo().getOrderNo(),
                warehouseId, // 使用审核时指定的仓库ID
                warehouseName, // 使用查询到的仓库名称
                StockInStatusConstant.STATUS_PENDING, // 待确认状态
                purchaseOrder.getOrderInfo().getTotalAmount(),
                "由采购订单" + purchaseOrder.getOrderInfo().getOrderNo() + "自动生成"
        );

        // 创建入库单聚合根
        StockIn stockIn = new StockIn(null, purchaseOrder.getTenantId(), stockInInfo);

        // 添加入库明细
        List<PurchaseOrderItem> orderItems = purchaseOrder.getItems();
        if (orderItems != null && !orderItems.isEmpty()) {
            for (PurchaseOrderItem orderItem : orderItems) {
                // 生成批次号: BATCH + 日期yyyyMMdd + 随机4位
                String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
                String randomSuffix = String.format("%04d", (int) (Math.random() * 10000));
                String batchNo = "BATCH" + dateStr + randomSuffix;

                StockInItemInfo itemInfo = new StockInItemInfo(
                        orderItem.getOrderItemInfo().getMaterialId(),
                        orderItem.getOrderItemInfo().getQuantity(),
                        orderItem.getOrderItemInfo().getUnitPrice(),
                        orderItem.getOrderItemInfo().getSubtotal(),
                        batchNo // 创建入库单时即确定批次号
                );
                StockInItem stockInItem = new StockInItem(null, null, itemInfo);
                stockIn.addItem(stockInItem);
            }
        }

        log.info("创建采购入库单领域对象: stockInNo={}, purchaseOrderId={}",
                stockInNo, purchaseOrder.getId());

        return stockIn;
    }
}
