package com.erp.finance.infrastructure.event;

import com.erp.common.mq.RabbitMQConstants;
import com.erp.common.tenant.TenantContextHolder;
import com.erp.finance.application.service.AccountsPayableAppService;
import com.erp.finance.application.service.AccountsReceivableAppService;
import com.rabbitmq.client.Channel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * 财务微服务事件监听器
 * <p>监听采购订单审核、入库确认等事件，自动创建或更新应付账款</p>
 *
 * @author ERP Team
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class FinanceEventListener {

    private final AccountsPayableAppService accountsPayableAppService;
    private final AccountsReceivableAppService accountsReceivableAppService;

    /**
     * 事件处理器映射表
     * key: 事件类型（使用类名）
     * value: 事件处理逻辑
     */
    private final Map<String, Consumer<Map<String, Object>>> eventHandlers = Map.of(
            RabbitMQConstants.EVENT_PURCHASE_ORDER_AUDITED, this::handlePurchaseOrderAudited,
            RabbitMQConstants.EVENT_SALE_ORDER_APPROVED, this::handleSaleOrderApproved,
            RabbitMQConstants.EVENT_INBOUND_CONFIRMED, this::handleInboundConfirmed,
            RabbitMQConstants.EVENT_OUTBOUND_CONFIRMED, this::handleOutboundConfirmed
    );

    /**
     * 监听财务相关事件(RabbitMQ)
     * <p>处理跨微服务的事件消息,使用手动ACK确保消息可靠性</p>
     * <p>重试策略：最多重试3次，超过后进入死信队列</p>
     *
     * @param message MQ消息
     * @param channel RabbitMQ通道
     * @param event   事件数据
     */
    @RabbitListener(queues = RabbitMQConstants.FINANCE_QUEUE, ackMode = "MANUAL")
    public void handleFinanceEvent(Message message, Channel channel, Map<String, Object> event) {
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        log.info("收到财务事件消息: deliveryTag={}, body={}", deliveryTag, event);

        try {
            // 提取事件类型
            String eventType = (String) event.get("eventType");
            if (eventType == null) {
                log.error("MQ消息缺少eventType字段: {}", event);
                channel.basicAck(deliveryTag, false);
                return;
            }

            // 路由到对应的事件处理器
            Consumer<Map<String, Object>> handler = eventHandlers.get(eventType);
            if (handler != null) {
                handler.accept(event);
            } else {
                log.warn("未知的财务事件类型: {}", eventType);
            }

            // 业务处理成功,手动ACK
            channel.basicAck(deliveryTag, false);
            log.debug("消息处理成功,已ACK: deliveryTag={}", deliveryTag);

        } catch (IOException | RuntimeException e) {
            // 获取重试次数
            Integer retryCount = getRetryCount(message);
            log.error("处理财务事件消息失败: deliveryTag={}, retryCount={}", deliveryTag, retryCount, e);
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
     * 处理采购订单审核通过事件
     */
    private void handlePurchaseOrderAudited(Map<String, Object> event) {
        Long purchaseOrderId = parseLongValue(event.get("purchaseOrderId"));
        String purchaseOrderNo = (String) event.get("purchaseOrderNo");
        Long supplierId = parseLongValue(event.get("supplierId"));
        String supplierName = (String) event.get("supplierName");
        BigDecimal totalAmount = parseBigDecimalValue(event.get("totalAmount"));

        if (purchaseOrderId != null && supplierId != null && totalAmount != null) {
            accountsPayableAppService.generateAccountsPayableFromEvent(purchaseOrderId, purchaseOrderNo, supplierId, supplierName, totalAmount);
        } else {
            log.warn("采购订单审核事件缺少必要字段");
        }
    }

    /**
     * 处理销售订单审核通过事件
     */
    private void handleSaleOrderApproved(Map<String, Object> event) {
        Long saleOrderId = parseLongValue(event.get("saleOrderId"));
        String orderNo = (String) event.get("orderNo");
        Long customerId = parseLongValue(event.get("customerId"));
        String customerName = (String) event.get("customerName");
        BigDecimal totalAmount = parseBigDecimalValue(event.get("totalAmount"));

        if (saleOrderId != null && totalAmount != null) {
            accountsReceivableAppService.generateAccountsReceivableFromEvent(
                    saleOrderId, orderNo, customerId, customerName, totalAmount);
        } else {
            log.warn("销售订单审核事件缺少必要字段: saleOrderId={}, totalAmount={}", saleOrderId, totalAmount);
        }
    }

    /**
     * 处理入库确认事件
     */
    private void handleInboundConfirmed(Map<String, Object> event) {
        Long purchaseOrderId = parseLongValue(event.get("purchaseOrderId"));
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> items =
                (List<Map<String, Object>>) event.get("items");

        if (purchaseOrderId != null && items != null && !items.isEmpty()) {
            accountsPayableAppService.adjustAccountsPayableByInbound(purchaseOrderId, items);
        } else {
            log.warn("入库确认事件缺少必要字段");
        }
    }

    /**
     * 处理出库确认事件
     */
    private void handleOutboundConfirmed(Map<String, Object> event) {
        Long saleOrderId = parseLongValue(event.get("saleOrderId"));
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> items = (List<Map<String, Object>>) event.get("items");

        if (saleOrderId != null && items != null && !items.isEmpty()) {
            accountsReceivableAppService.adjustAccountsReceivableByOutbound(saleOrderId, items);
        } else {
            log.warn("出库确认事件缺少必要字段: saleOrderId={}, items={}", saleOrderId, items);
        }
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
