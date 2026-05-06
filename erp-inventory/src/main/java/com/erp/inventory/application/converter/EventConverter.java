package com.erp.inventory.application.converter;

import com.erp.common.exception.BusinessException;
import com.erp.common.exception.ErrorCodeEnum;
import com.erp.inventory.domain.dto.InboundOrderItemReqDTO;
import com.erp.inventory.domain.dto.InboundOrderReqDTO;
import com.erp.inventory.domain.dto.OutboundOrderItemReqDTO;
import com.erp.inventory.domain.dto.OutboundOrderReqDTO;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * MQ事件转换器
 * <p>将MQ消息转换为应用层DTO对象，仅做数据映射，不包含业务逻辑</p>
 *
 * @author ERP Team
 */
@Slf4j
public class EventConverter {

    private EventConverter() {
    }

    /**
     * 将采购订单审核通过事件消息转换为入库单请求DTO
     * <p>仅做数据映射，不设置业务状态、备注等字段</p>
     *
     * @param message MQ消息
     * @return 入库单请求DTO
     */
    @SuppressWarnings("unchecked")
    public static InboundOrderReqDTO convertPurchaseOrderAuditedToInboundOrderReq(Map<String, Object> message) {
        try {
            log.debug("开始转换MQ消息: {}", message);

            // 提取采购订单信息（纯数据映射）
            Long purchaseOrderId = parseLongValue(message.get("purchaseOrderId"));
            String purchaseOrderNo = message.containsKey("purchaseOrderNo") && message.get("purchaseOrderNo") != null
                    ? message.get("purchaseOrderNo").toString() : null;
            BigDecimal totalAmount = message.containsKey("totalAmount") && message.get("totalAmount") != null
                    ? new BigDecimal(message.get("totalAmount").toString()) : null;
            Long warehouseId = parseLongValue(message.get("warehouseId"));
            String warehouseName = message.containsKey("warehouseName") && message.get("warehouseName") != null
                    ? message.get("warehouseName").toString() : null;
            List<Map<String, Object>> itemsData = (List<Map<String, Object>>) message.get("items");

            log.debug("提取到采购订单ID: {}, 订单编号: {}, 总金额: {}, 仓库ID: {}, 仓库名称: {}, 明细数量: {}",
                    purchaseOrderId, purchaseOrderNo, totalAmount, warehouseId, warehouseName,
                    itemsData != null ? itemsData.size() : 0);

            // 构建入库单请求DTO（纯数据映射）
            InboundOrderReqDTO reqDTO = new InboundOrderReqDTO();
            reqDTO.setPurchaseOrderId(purchaseOrderId);
            reqDTO.setPurchaseOrderNo(purchaseOrderNo);
            reqDTO.setWarehouseId(warehouseId);
            reqDTO.setWarehouseName(warehouseName);
            reqDTO.setTotalAmount(totalAmount);
            // 注意：status、remark、inboundDate等业务字段由应用服务设置

            // 构建入库明细（纯数据映射）
            List<InboundOrderItemReqDTO> items = new ArrayList<>();
            if (itemsData != null && !itemsData.isEmpty()) {
                for (Map<String, Object> itemData : itemsData) {
                    InboundOrderItemReqDTO itemDTO = new InboundOrderItemReqDTO();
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
            }
            reqDTO.setItems(items);

            log.debug("成功转换MQ消息为入库单请求DTO");
            return reqDTO;

        } catch (ClassCastException e) {
            log.error("MQ消息字段类型错误，期望类型与实际类型不匹配", e);
            throw new BusinessException(ErrorCodeEnum.MQ_MESSAGE_FIELD_TYPE_ERROR);
        } catch (RuntimeException e) {
            log.error("转换采购订单审核事件消息失败，消息内容: {}", message, e);
            throw new BusinessException(ErrorCodeEnum.MQ_MESSAGE_FORMAT_ERROR);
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
            throw new BusinessException(ErrorCodeEnum.VALIDATION_ERROR);
        }
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        if (value instanceof String) {
            try {
                return Long.parseLong((String) value);
            } catch (NumberFormatException e) {
                throw new BusinessException(ErrorCodeEnum.VALIDATION_ERROR);
            }
        }
        throw new BusinessException(ErrorCodeEnum.VALIDATION_ERROR);
    }

    /**
     * 将销售订单审核通过事件消息转换为出库单请求DTO
     * <p>仅做数据映射，不设置业务状态、备注等字段</p>
     *
     * @param message MQ消息
     * @return 出库单请求DTO
     */
    @SuppressWarnings("unchecked")
    public static OutboundOrderReqDTO convertSaleOrderApprovedToOutboundOrderReq(Map<String, Object> message) {
        try {
            log.debug("开始转换销售订单MQ消息: {}", message);

            // 提取销售订单信息（纯数据映射）
            Long saleOrderId = parseLongValue(message.get("saleOrderId"));
            String orderNo = message.containsKey("orderNo") && message.get("orderNo") != null
                    ? message.get("orderNo").toString() : null;
            Long customerId = message.containsKey("customerId") && message.get("customerId") != null
                    ? parseLongValue(message.get("customerId")) : null;
            String customerName = message.containsKey("customerName") && message.get("customerName") != null
                    ? message.get("customerName").toString() : null;
            BigDecimal totalAmount = message.containsKey("totalAmount") && message.get("totalAmount") != null
                    ? new BigDecimal(message.get("totalAmount").toString()) : java.math.BigDecimal.ZERO;
            Long warehouseId = parseLongValue(message.get("warehouseId"));
            String warehouseName = message.containsKey("warehouseName") && message.get("warehouseName") != null
                    ? message.get("warehouseName").toString() : null;
            List<Map<String, Object>> itemsData = (List<Map<String, Object>>) message.get("items");

            log.debug("提取到销售订单ID: {}, 订单编号: {}, 客户ID: {}, 客户名称: {}, 总金额: {}, 仓库ID: {}, 仓库名称: {}, 明细数量: {}",
                    saleOrderId, orderNo, customerId, customerName, totalAmount, warehouseId, warehouseName,
                    itemsData != null ? itemsData.size() : 0);

            // 构建出库单请求DTO（纯数据映射）
            OutboundOrderReqDTO reqDTO = new OutboundOrderReqDTO();
            reqDTO.setSaleOrderId(saleOrderId);
            reqDTO.setSaleOrderNo(orderNo);
            reqDTO.setWarehouseId(warehouseId);
            reqDTO.setWarehouseName(warehouseName);
            reqDTO.setTotalAmount(totalAmount);
            // 注意：status、remark、outboundDate等业务字段由应用服务设置

            // 构建出库明细（纯数据映射）
            List<OutboundOrderItemReqDTO> items = new ArrayList<>();
            if (itemsData != null && !itemsData.isEmpty()) {
                for (Map<String, Object> itemData : itemsData) {
                    OutboundOrderItemReqDTO itemDTO = new OutboundOrderItemReqDTO();
                    itemDTO.setMaterialId(parseLongValue(itemData.get("materialId")));
                    itemDTO.setOutboundQuantity(new BigDecimal(itemData.get("quantity").toString()));
                    itemDTO.setUnitPrice(new BigDecimal(itemData.get("unitPrice").toString()));
                    itemDTO.setSubtotal(new BigDecimal(itemData.get("subtotal").toString()));
                    items.add(itemDTO);
                }
            }
            reqDTO.setItems(items);

            log.debug("成功转换MQ消息为出库单请求DTO, totalAmount: {}", reqDTO.getTotalAmount());
            return reqDTO;

        } catch (ClassCastException e) {
            log.error("MQ消息字段类型错误，期望类型与实际类型不匹配", e);
            throw new BusinessException(ErrorCodeEnum.MQ_MESSAGE_FIELD_TYPE_ERROR);
        } catch (RuntimeException e) {
            log.error("转换销售订单审核事件消息失败，消息内容: {}", message, e);
            throw new BusinessException(ErrorCodeEnum.MQ_MESSAGE_FORMAT_ERROR);
        }
    }
}
