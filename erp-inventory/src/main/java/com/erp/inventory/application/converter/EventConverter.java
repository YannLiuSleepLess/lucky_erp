package com.erp.inventory.application.converter;

import com.erp.inventory.application.dto.InboundOrderItemReqDTO;
import com.erp.inventory.application.dto.InboundOrderReqDTO;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * MQ事件转换器
 * <p>将MQ消息转换为应用层DTO对象</p>
 *
 * @author ERP Team
 */
@Slf4j
public class EventConverter {

    private EventConverter() {
    }

    /**
     * 将采购订单审核通过事件消息转换为入库单请求DTO
     *
     * @param message MQ消息
     * @return 入库单请求DTO
     */
    @SuppressWarnings("unchecked")
    public static InboundOrderReqDTO convertPurchaseOrderAuditedToInboundOrderReq(Map<String, Object> message) {
        try {
            log.debug("开始转换MQ消息: {}", message);

            // 验证必要字段
            if (!message.containsKey("purchaseOrderId")) {
                throw new IllegalArgumentException("消息缺少必要字段: purchaseOrderId");
            }
            if (!message.containsKey("totalAmount")) {
                throw new IllegalArgumentException("消息缺少必要字段: totalAmount");
            }
            if (!message.containsKey("warehouseId")) {
                throw new IllegalArgumentException("消息缺少必要字段: warehouseId");
            }
            if (!message.containsKey("items")) {
                throw new IllegalArgumentException("消息缺少必要字段: items");
            }

            // 提取采购订单信息
            Long purchaseOrderId = parseLongValue(message.get("purchaseOrderId"));
            String purchaseOrderNo = message.containsKey("purchaseOrderNo") && message.get("purchaseOrderNo") != null
                    ? message.get("purchaseOrderNo").toString() : null;
            BigDecimal totalAmount = new BigDecimal(message.get("totalAmount").toString());
            Long warehouseId = parseLongValue(message.get("warehouseId"));
            String warehouseName = message.containsKey("warehouseName") && message.get("warehouseName") != null
                    ? message.get("warehouseName").toString() : null;
            List<Map<String, Object>> itemsData = (List<Map<String, Object>>) message.get("items");

            log.debug("提取到采购订单ID: {}, 订单编号: {}, 总金额: {}, 仓库ID: {}, 仓库名称: {}, 明细数量: {}",
                    purchaseOrderId, purchaseOrderNo, totalAmount, warehouseId, warehouseName,
                    itemsData != null ? itemsData.size() : 0);

            // 构建入库单请求DTO
            InboundOrderReqDTO reqDTO = new InboundOrderReqDTO();
            reqDTO.setPurchaseOrderId(purchaseOrderId);
            reqDTO.setPurchaseOrderNo(purchaseOrderNo);
            reqDTO.setInboundDate(null); // 入库日期留空，待库存确认时才填入
            reqDTO.setWarehouseId(warehouseId);
            reqDTO.setWarehouseName(warehouseName);
            reqDTO.setStatus(1); // 待确认状态
            reqDTO.setRemark("由采购订单自动生成");
            reqDTO.setTotalAmount(totalAmount);

            // 构建入库明细
            List<InboundOrderItemReqDTO> items = new ArrayList<>();
            if (itemsData != null && !itemsData.isEmpty()) {
                for (int i = 0; i < itemsData.size(); i++) {
                    Map<String, Object> itemData = itemsData.get(i);
                    log.debug("处理第{}个明细项: {}", i + 1, itemData);

                    InboundOrderItemReqDTO itemDTO = new InboundOrderItemReqDTO();

                    if (!itemData.containsKey("materialId")) {
                        throw new IllegalArgumentException("明细项缺少必要字段: materialId");
                    }
                    if (!itemData.containsKey("quantity")) {
                        throw new IllegalArgumentException("明细项缺少必要字段: quantity");
                    }
                    if (!itemData.containsKey("unitPrice")) {
                        throw new IllegalArgumentException("明细项缺少必要字段: unitPrice");
                    }
                    if (!itemData.containsKey("subtotal")) {
                        throw new IllegalArgumentException("明细项缺少必要字段: subtotal");
                    }

                    itemDTO.setMaterialId(parseLongValue(itemData.get("materialId")));
                    itemDTO.setInboundQuantity(new BigDecimal(itemData.get("quantity").toString()));
                    itemDTO.setActualUnitPrice(new BigDecimal(itemData.get("unitPrice").toString()));
                    itemDTO.setSubTotal(new BigDecimal(itemData.get("subtotal").toString()));
                    // 从事件中获取批次号（如果存在）
                    if (itemData.containsKey("batchNo") && itemData.get("batchNo") != null) {
                        itemDTO.setBatchNo(itemData.get("batchNo").toString());
                    }
                    items.add(itemDTO);
                }
            } else {
                log.warn("采购订单明细为空，采购订单ID: {}", purchaseOrderId);
            }
            reqDTO.setItems(items);

            log.debug("成功转换MQ消息为入库单请求DTO");
            return reqDTO;

        } catch (IllegalArgumentException e) {
            // 参数验证错误，直接抛出
            log.error("MQ消息格式验证失败: {}", e.getMessage());
            throw e;
        } catch (ClassCastException e) {
            // 类型转换错误
            log.error("MQ消息字段类型错误，期望类型与实际类型不匹配", e);
            throw new IllegalArgumentException("MQ消息字段类型错误: " + e.getMessage(), e);
        } catch (RuntimeException e) {
            log.error("转换采购订单审核事件消息失败，消息内容: {}", message, e);
            throw new IllegalArgumentException("MQ消息格式错误，无法转换为入库单请求: " + e.getMessage(), e);
        }
    }

    /**
     * 安全解析 Long 值（兼容 String 和 Number 类型）
     * Jackson 序列化大数字时可能转为 String，需要兼容处理
     *
     * @param value 待解析的值
     * @return Long 值
     */
    private static Long parseLongValue(Object value) {
        if (value == null) {
            throw new IllegalArgumentException("值为 null");
        }
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        if (value instanceof String) {
            try {
                return Long.parseLong((String) value);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("无法解析为 Long: " + value, e);
            }
        }
        throw new IllegalArgumentException("不支持的类型: " + value.getClass().getName());
    }
}
