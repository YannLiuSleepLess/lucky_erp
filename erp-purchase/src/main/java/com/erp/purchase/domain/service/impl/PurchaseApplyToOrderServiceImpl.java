package com.erp.purchase.domain.service.impl;

import com.erp.common.exception.BusinessException;
import com.erp.common.utils.BusinessNoGenerator;
import com.erp.purchase.constant.PurchaseApplyStatusConstant;
import com.erp.purchase.constant.PurchaseOrderStatusConstant;
import com.erp.purchase.domain.dto.DefaultSupplierInfoDTO;
import com.erp.purchase.domain.entity.PurchaseApply;
import com.erp.purchase.domain.entity.PurchaseApplyItem;
import com.erp.purchase.domain.entity.PurchaseOrder;
import com.erp.purchase.domain.entity.PurchaseOrderItem;
import com.erp.purchase.domain.entity.valueobject.OrderInfo;
import com.erp.purchase.domain.entity.valueobject.OrderItemInfo;
import com.erp.purchase.domain.repository.PurchaseApplyRepository;
import com.erp.purchase.domain.repository.PurchaseOrderRepository;
import com.erp.purchase.domain.service.PurchaseApplyToOrderService;
import com.erp.purchase.exception.PurchaseErrorCodeEnum;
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
    private final BusinessNoGenerator businessNoGenerator;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<PurchaseOrder> convertToOrders(Long purchaseApplyId, Map<Long, DefaultSupplierInfoDTO> materialSupplierMap) {
        // 1. 查询申请单
        PurchaseApply purchaseApply = purchaseApplyRepository.findById(purchaseApplyId);
        if (purchaseApply == null) {
            throw new BusinessException(PurchaseErrorCodeEnum.PURCHASE_APPLY_NOT_FOUND);
        }
        if (!canConvert(purchaseApplyId)) {
            throw new IllegalStateException("采购申请状态不允许转订单");
        }

        // 2. 按物料的默认供应商分组（使用传入的materialSupplierMap）
        Map<Long, List<PurchaseApplyItem>> itemsBySupplier = new HashMap<>();
        List<String> missingSupplierMaterials = new ArrayList<>();

        for (PurchaseApplyItem item : purchaseApply.getItems()) {
            Long materialId = item.getApplyItemInfo().getMaterialId();

            // ✅ 直接使用传入的供应信息，不再查询
            DefaultSupplierInfoDTO supplierInfo = materialSupplierMap != null ? materialSupplierMap.get(materialId) : null;
            if (supplierInfo == null || supplierInfo.getSupplierId() == null) {
                log.warn("物料{}没有配置默认供应商", materialId);
                missingSupplierMaterials.add("物料ID: " + materialId);
                continue;
            }

            Long supplierId = supplierInfo.getSupplierId();
            itemsBySupplier.computeIfAbsent(supplierId, k -> new ArrayList<>()).add(item);
        }

        // 如果有物料缺少默认供应商，抛出异常阻止转换
        if (!missingSupplierMaterials.isEmpty()) {
            String errorMsg = String.format("以下物料未配置默认供应商，无法生成采购订单：%s",
                    String.join(", ", missingSupplierMaterials));
            log.error(errorMsg);
            throw new IllegalStateException(errorMsg);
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

            // ✅ 从任意一个物料的供应信息中获取供应商名称（同一供应商的名称相同）
            String supplierName = null;
            for (PurchaseApplyItem item : items) {
                Long materialId = item.getApplyItemInfo().getMaterialId();
                DefaultSupplierInfoDTO info = materialSupplierMap.get(materialId);
                if (info != null && info.getSupplierName() != null) {
                    supplierName = info.getSupplierName();
                    break;
                }
            }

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

                // ✅ 从传入的供应信息中获取价格，无需再次查询
                DefaultSupplierInfoDTO materialSupplierInfo = materialSupplierMap.get(materialId);
                BigDecimal unitPrice = materialSupplierInfo != null ? materialSupplierInfo.getSupplyPrice() : null;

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
