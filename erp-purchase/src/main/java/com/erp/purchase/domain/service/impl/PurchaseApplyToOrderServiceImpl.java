package com.erp.purchase.domain.service.impl;

import com.erp.common.utils.BusinessNoGenerator;
import com.erp.purchase.constant.PurchaseApplyStatusConstant;
import com.erp.purchase.constant.PurchaseOrderStatusConstant;
import com.erp.purchase.domain.entity.PurchaseApply;
import com.erp.purchase.domain.entity.PurchaseApplyItem;
import com.erp.purchase.domain.entity.PurchaseOrder;
import com.erp.purchase.domain.entity.PurchaseOrderItem;
import com.erp.purchase.domain.entity.valueobject.OrderInfo;
import com.erp.purchase.domain.entity.valueobject.OrderItemInfo;
import com.erp.purchase.domain.repository.PurchaseApplyRepository;
import com.erp.purchase.domain.repository.PurchaseOrderRepository;
import com.erp.purchase.domain.service.MaterialSupplierDomainService;
import com.erp.purchase.domain.service.PurchaseApplyToOrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class PurchaseApplyToOrderServiceImpl implements PurchaseApplyToOrderService {

    private final PurchaseApplyRepository purchaseApplyRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final MaterialSupplierDomainService materialSupplierDomainService;
    private final BusinessNoGenerator businessNoGenerator;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<PurchaseOrder> convertToOrders(Long purchaseApplyId) {
        // 1. 查询申请单
        PurchaseApply purchaseApply = purchaseApplyRepository.findById(purchaseApplyId);
        if (purchaseApply == null) {
            throw new IllegalArgumentException("采购申请不存在");
        }
        if (!canConvert(purchaseApplyId)) {
            throw new IllegalStateException("采购申请状态不允许转订单");
        }

        // 2. 按物料的默认供应商分组
        Map<Long, List<PurchaseApplyItem>> itemsBySupplier = new HashMap<>();

        for (PurchaseApplyItem item : purchaseApply.getItems()) {
            Long materialId = item.getApplyItemInfo().getMaterialId();

            // 通过领域服务获取默认供应商ID
            Long supplierId = materialSupplierDomainService.getDefaultSupplierId(materialId);
            if (supplierId == null) {
                log.warn("物料{}没有配置默认供应商", materialId);
                continue;
            }

            itemsBySupplier.computeIfAbsent(supplierId, k -> new ArrayList<>()).add(item);
        }

        if (itemsBySupplier.isEmpty()) {
            throw new IllegalStateException("申请单中没有有效的物料-供应商关系");
        }

        // 3. 为每个供应商创建一个订单
        List<PurchaseOrder> orders = new ArrayList<>();
        LocalDateTime purchaseDate = LocalDateTime.now();

        for (Map.Entry<Long, List<PurchaseApplyItem>> entry : itemsBySupplier.entrySet()) {
            Long supplierId = entry.getKey();
            List<PurchaseApplyItem> items = entry.getValue();

            // 生成采购订单号（PO + 日期 + Redis自增序列号）
            String orderNo = businessNoGenerator.generatePurchaseOrderNo();
            BigDecimal totalAmount = BigDecimal.ZERO;

            // 查询供应商名称（冗余字段）
            String supplierName = materialSupplierDomainService.getSupplierName(supplierId);

            OrderInfo orderInfo = new OrderInfo(
                    orderNo,
                    purchaseDate,
                    supplierId,
                    supplierName,
                    PurchaseOrderStatusConstant.STATUS_DRAFT,
                    totalAmount,
                    "由采购申请" + purchaseApply.getApplyInfo().getApplyNo() + "自动生成",
                    purchaseApplyId
            );

            PurchaseOrder order = new PurchaseOrder(null, purchaseApply.getTenantId(), orderInfo);

            // 添加明细并计算总价
            for (PurchaseApplyItem applyItem : items) {
                Long materialId = applyItem.getApplyItemInfo().getMaterialId();
                BigDecimal quantity = applyItem.getApplyItemInfo().getApplyQuantity();

                // 通过领域服务获取供应价格
                BigDecimal unitPrice = materialSupplierDomainService.getSupplyPrice(materialId, supplierId);
                if (unitPrice == null) {
                    log.warn("物料{}与供应商{}没有配置供应价格", materialId, supplierId);
                    unitPrice = BigDecimal.ZERO;
                }

                BigDecimal subtotal = unitPrice.multiply(quantity);
                totalAmount = totalAmount.add(subtotal);

                OrderItemInfo orderItemInfo = new OrderItemInfo(
                        materialId,
                        quantity,
                        unitPrice,
                        subtotal
                );
                PurchaseOrderItem orderItem = new PurchaseOrderItem(null, null, orderItemInfo);
                order.addItem(orderItem);
            }

            // 更新订单总金额
            order.updateOrderInfo(new OrderInfo(
                    orderInfo.getOrderNo(),
                    orderInfo.getPurchaseDate(),
                    orderInfo.getSupplierId(),
                    orderInfo.getSupplierName(),
                    orderInfo.getStatus(),
                    totalAmount,
                    orderInfo.getRemark(),
                    orderInfo.getSourceApplyId()
            ));

            orders.add(purchaseOrderRepository.save(order));
        }

        log.info("采购申请{}拆单生成{}个订单", purchaseApplyId, orders.size());
        return orders;
    }

    @Override
    public boolean canConvert(Long purchaseApplyId) {
        PurchaseApply purchaseApply = purchaseApplyRepository.findById(purchaseApplyId);
        if (purchaseApply == null || purchaseApply.getApplyInfo() == null) {
            return false;
        }
        Integer auditStatus = purchaseApply.getApplyInfo().getAuditStatus();
        return auditStatus != null && auditStatus == PurchaseApplyStatusConstant.AUDIT_STATUS_APPROVED;
    }
}
