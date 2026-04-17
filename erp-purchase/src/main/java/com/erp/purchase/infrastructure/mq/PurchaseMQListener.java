package com.erp.purchase.infrastructure.mq;

import com.erp.common.mq.RabbitMQConstants;
import com.erp.common.tenant.TenantContextHolder;
import com.erp.purchase.constant.PurchaseOrderStatusConstant;
import com.erp.purchase.constant.StockInStatusConstant;
import com.erp.purchase.domain.entity.PurchaseOrder;
import com.erp.purchase.domain.entity.StockIn;
import com.erp.purchase.domain.repository.PurchaseOrderRepository;
import com.erp.purchase.domain.repository.StockInRepository;
import com.rabbitmq.client.Channel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * 采购微服务RabbitMQ监听器
 * <p>监听入库确认和付款完成事件，更新采购相关状态</p>
 *
 * @author ERP Team
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PurchaseMQListener {

    private final StockInRepository stockInRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;

    /**
     * 事件处理器映射表
     */
    private final Map<String, Consumer<Map<String, Object>>> eventHandlers = Map.of(
            "InboundConfirmedEvent", this::handleInboundConfirmed,
            "PaymentCompletedEvent", this::handlePaymentCompleted
    );

    /**
     * 监听采购相关事件
     * <p>根据事件类型路由到不同的处理方法，使用手动ACK确保消息可靠性</p>
     * <p>重试策略：最多重试3次，超过后进入死信队列</p>
     *
     * @param message     MQ消息
     * @param channel     RabbitMQ通道
     * @param messageBody 消息体
     */
    @RabbitListener(queues = RabbitMQConstants.PURCHASE_QUEUE, ackMode = "MANUAL")
    public void handlePurchaseEvent(Message message, Channel channel, Map<String, Object> messageBody) {
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        log.info("收到采购队列MQ消息: deliveryTag={}, body={}", deliveryTag, messageBody);

        try {
            // 提取事件类型并路由
            String eventType = (String) messageBody.get("eventType");
            if (eventType == null) {
                log.error("MQ消息缺少eventType字段: {}", messageBody);
                channel.basicAck(deliveryTag, false);
                return;
            }

            // 路由到对应的事件处理器
            Consumer<Map<String, Object>> handler = eventHandlers.get(eventType);
            if (handler != null) {
                handler.accept(messageBody);
            } else {
                log.warn("未知的采购事件类型: {}", eventType);
            }

            // 业务处理成功，手动ACK
            channel.basicAck(deliveryTag, false);
            log.debug("消息处理成功，已ACK: deliveryTag={}", deliveryTag);

        } catch (IOException | RuntimeException e) {
            // 获取重试次数
            Integer retryCount = getRetryCount(message);
            log.error("处理采购队列MQ消息失败: deliveryTag={}, retryCount={}", deliveryTag, retryCount, e);

            try {
                if (retryCount >= 3) {
                    // 超过最大重试次数，拒绝消息并进入死信队列
                    channel.basicNack(deliveryTag, false, false);
                    log.error("消息重试次数已达上限({})，已转入死信队列: deliveryTag={}", retryCount, deliveryTag);
                } else {
                    // 重新入队重试
                    channel.basicNack(deliveryTag, false, true);
                    log.warn("消息已NACK并重新入队，当前重试次数: {}/3, deliveryTag={}", retryCount, deliveryTag);
                }
            } catch (IOException ioException) {
                log.error("NACK消息失败: deliveryTag={}", deliveryTag, ioException);
            }
        } finally {
            TenantContextHolder.clear();
        }
    }

    /**
     * 获取消息重试次数
     *
     * @param message MQ消息
     * @return 重试次数
     */
    private int getRetryCount(Message message) {
        Object xDeathHeader = message.getMessageProperties().getHeader("x-death");
        if (xDeathHeader instanceof List) {
            List<?> deathList = (List<?>) xDeathHeader;
            if (!deathList.isEmpty()) {
                Map<?, ?> deathInfo = (Map<?, ?>) deathList.get(0);
                Object count = deathInfo.get("count");
                if (count instanceof Number) {
                    return ((Number) count).intValue();
                }
            }
        }
        return 0;
    }

    /**
     * 处理入库单确认事件
     * <p>当库存微服务确认入库后，更新采购入库单状态为已完成</p>
     *
     * @param messageBody MQ消息
     */
    private void handleInboundConfirmed(Map<String, Object> messageBody) {
        log.info("收到入库单确认MQ消息: {}", messageBody);

        // 提取租户ID并设置上下文
        Long tenantId = parseLongValue(messageBody.get("tenantId"));
        TenantContextHolder.setTenantId(tenantId);

        // 提取采购订单ID
        Long purchaseOrderId = parseLongValue(messageBody.get("purchaseOrderId"));

        // 根据采购订单ID查找对应的采购入库单
        List<StockIn> stockIns = stockInRepository.findByPurchaseOrderId(purchaseOrderId);

        if (stockIns == null || stockIns.isEmpty()) {
            log.warn("未找到采购订单ID {} 对应的采购入库单", purchaseOrderId);
            return;
        }

        // 更新所有关联的采购入库单状态为已完成
        for (StockIn stockIn : stockIns) {
            if (stockIn.getStockInInfo() != null && stockIn.getStockInInfo().getStatus() != StockInStatusConstant.STATUS_COMPLETED) {
                stockIn.complete();
                // 同时更新入库日期为当前时间
                stockIn.updateStockInDate(LocalDateTime.now());
                stockInRepository.update(stockIn);
                log.info("成功更新采购入库单状态为已完成，入库单ID: {}, 入库单号: {}",
                        stockIn.getId(), stockIn.getStockInInfo().getStockInNo());
            }
        }
    }

    /**
     * 处理付款完成事件
     * <p>当财务微服务确认应付账款全部付清后，更新采购订单的付款状态</p>
     *
     * @param messageBody MQ消息
     */
    private void handlePaymentCompleted(Map<String, Object> messageBody) {
        log.info("收到付款完成MQ消息: {}", messageBody);

        // 提取租户ID并设置上下文
        Long tenantId = parseLongValue(messageBody.get("tenantId"));
        if (tenantId == null) {
            log.warn("付款完成事件中租户ID为空");
            return;
        }
        TenantContextHolder.setTenantId(tenantId);

        // 提取事件数据
        Long accountsPayableId = parseLongValue(messageBody.get("accountsPayableId"));
        Long purchaseOrderId = parseLongValue(messageBody.get("purchaseOrderId"));
        Long supplierId = parseLongValue(messageBody.get("supplierId"));
        BigDecimal paymentAmount = parseBigDecimalValue(messageBody.get("paymentAmount"));
        String paymentMethod = (String) messageBody.get("paymentMethod");

        log.info("付款完成事件处理：应付账款ID={}, 采购订单ID={}, 供应商ID={}, 付款金额={}, 付款方式={}",
                accountsPayableId, purchaseOrderId, supplierId, paymentAmount, paymentMethod);

        // 查询采购订单
        PurchaseOrder purchaseOrder = purchaseOrderRepository.findById(purchaseOrderId);
        if (purchaseOrder == null) {
            log.warn("未找到采购订单ID: {}", purchaseOrderId);
            return;
        }

        // 检查订单状态是否为已审核，只有已审核的订单才能标记为完成
        Integer currentStatus = purchaseOrder.getOrderInfo().getStatus();
        if (currentStatus == null || currentStatus != PurchaseOrderStatusConstant.STATUS_AUDITED) {
            log.warn("采购订单当前状态不是已审核，无法标记为完成。订单ID: {}, 当前状态: {}", purchaseOrderId, currentStatus);
            return;
        }

        // 将订单状态更新为已完成
        purchaseOrder.complete();
        purchaseOrderRepository.update(purchaseOrder);
        log.info("付款完成，采购订单状态已更新为已完成。订单ID: {}, 订单号: {}",
                purchaseOrderId, purchaseOrder.getOrderInfo().getOrderNo());
    }

    /**
     * 安全解析 Long 值（兼容 String 和 Number 类型）
     * Jackson 序列化大数字时可能转为 String，需要兼容处理
     *
     * @param value 待解析的值
     * @return Long 值，如果为 null 则返回 null
     */
    private Long parseLongValue(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        if (value instanceof String) {
            try {
                return Long.parseLong((String) value);
            } catch (NumberFormatException e) {
                log.warn("无法解析为 Long: {}", value);
                return null;
            }
        }
        log.warn("不支持的类型: {}", value.getClass().getName());
        return null;
    }

    /**
     * 安全解析 BigDecimal 值（兼容 String 和 Number 类型）
     *
     * @param value 待解析的值
     * @return BigDecimal 值，如果为 null 则返回 null
     */
    private BigDecimal parseBigDecimalValue(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number) {
            return new BigDecimal(value.toString());
        }
        if (value instanceof String) {
            try {
                return new BigDecimal((String) value);
            } catch (NumberFormatException e) {
                log.warn("无法解析为 BigDecimal: {}", value);
                return null;
            }
        }
        log.warn("不支持的类型: {}", value.getClass().getName());
        return null;
    }
}
