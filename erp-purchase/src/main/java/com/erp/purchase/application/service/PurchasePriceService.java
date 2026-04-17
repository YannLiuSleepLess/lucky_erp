package com.erp.purchase.application.service;

import com.erp.common.result.R;
import com.erp.purchase.infrastructure.feign.BasicDataFeignClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * 采购价格服务
 * <p>负责获取物料采购单价，支持多级兜底策略</p>
 *
 * @author ERP Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PurchasePriceService {

    private final BasicDataFeignClient basicDataFeignClient;

    /**
     * 获取物料采购单价
     * <p>优先级：默认供应商供应价 > 采购参考价 > 0</p>
     *
     * @param materialId 物料ID
     * @return 单价，如果无法获取则返回0
     */
    public BigDecimal getUnitPrice(Long materialId) {
        if (materialId == null) {
            log.warn("物料ID为空，返回单价0");
            return BigDecimal.ZERO;
        }

        try {
            // 优先级1: 从默认供应商的供应关系获取（最准确）
            R<Long> supplierResult = basicDataFeignClient.getDefaultSupplierId(materialId);
            if (supplierResult != null && supplierResult.getData() != null) {
                Long defaultSupplierId = supplierResult.getData();
                R<BigDecimal> priceResult = basicDataFeignClient.getSupplyPrice(materialId, defaultSupplierId);
                if (priceResult != null && priceResult.getData() != null) {
                    BigDecimal supplyPrice = priceResult.getData();
                    if (supplyPrice.compareTo(BigDecimal.ZERO) > 0) {
                        log.debug("物料[{}]从默认供应商[{}]获取供应价: {}", materialId, defaultSupplierId, supplyPrice);
                        return supplyPrice;
                    }
                }
            }

            // 优先级2: 从物料采购参考价获取（兜底）
            // TODO: 如果需要支持采购参考价，需要在BasicDataFeignClient中增加获取物料详情的方法
            // MaterialRespDTO material = basicDataFeignClient.getMaterialById(materialId);
            // if (material != null && material.getPurchaseReferencePrice() != null
            //         && material.getPurchaseReferencePrice().compareTo(BigDecimal.ZERO) > 0) {
            //     log.debug("物料[{}]使用采购参考价: {}", materialId, material.getPurchaseReferencePrice());
            //     return material.getPurchaseReferencePrice();
            // }

            // 优先级3: 返回0（允许后续补充）
            log.warn("物料[{}]无法获取价格，返回0", materialId);
            return BigDecimal.ZERO;

        } catch (RuntimeException e) {
            log.error("获取物料[{}]价格失败，返回0", materialId, e);
            return BigDecimal.ZERO;
        }
    }

    /**
     * 计算明细项小计
     *
     * @param materialId 物料ID
     * @param quantity   数量
     * @return 小计金额
     */
    public BigDecimal calculateSubtotal(Long materialId, BigDecimal quantity) {
        if (quantity == null || quantity.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal unitPrice = getUnitPrice(materialId);
        return unitPrice.multiply(quantity);
    }

    /**
     * 计算总金额
     *
     * @param itemPrices 明细项价格列表（已计算好的小计）
     * @return 总金额
     */
    public BigDecimal calculateTotalAmount(List<BigDecimal> itemPrices) {
        if (itemPrices == null || itemPrices.isEmpty()) {
            return BigDecimal.ZERO;
        }

        return itemPrices.stream()
                .filter(price -> price != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
