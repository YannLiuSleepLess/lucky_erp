package com.erp.common.event;

import com.erp.common.exception.BusinessException;
import com.erp.common.exception.ErrorCodeEnum;
import com.erp.common.mq.RabbitMQConstants;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 领域事件发布器（基于MQ）
 * <p>将所有领域事件发送到RabbitMQ，实现分布式微服务间的事件驱动通信</p>
 *
 * @author ERP Team
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnClass(RabbitTemplate.class)
public class DomainEventPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    /**
     * 发布领域事件到RabbitMQ
     *
     * @param event 要发布的领域事件
     */
    public void publish(BaseDomainEvent event) {
        log.info("Publishing domain event to MQ: eventId={}, eventType={}, tenantId={}",
                event.getEventId(), event.getClass().getSimpleName(), event.getTenantId());

        try {
            String exchange = determineExchange(event);
            String routingKey = determineRoutingKey(event);

            Map<String, Object> message = convertEventToMessage(event);

            rabbitTemplate.convertAndSend(exchange, routingKey, message);
            log.info("Successfully sent event to MQ: exchange={}, routingKey={}, eventId={}",
                    exchange, routingKey, event.getEventId());
        } catch (AmqpException e) {
            log.error("Failed to send event to MQ: eventId={}", event.getEventId(), e);
            throw new BusinessException(ErrorCodeEnum.MQ_SEND_ERROR.getCode(), "发送领域事件失败");
        }
    }

    /**
     * 确定交换机（统一使用主题交换机）
     */
    private String determineExchange(BaseDomainEvent event) {
        return RabbitMQConstants.EXCHANGE_TOPIC;
    }

    /**
     * 确定路由键
     * 格式: {sourceService}.{eventType}
     * 例如: erp-purchase.PurchaseOrderAuditedEvent
     */
    private String determineRoutingKey(BaseDomainEvent event) {
        String sourceService = event.getSourceService();
        String eventType = event.getClass().getSimpleName();

        if ("erp-purchase".equals(sourceService)) {
            return "purchase." + eventType;
        } else if ("erp-inventory".equals(sourceService)) {
            return "inventory." + eventType;
        } else if ("erp-finance".equals(sourceService)) {
            return "finance." + eventType;
        }

        return "unknown." + eventType;
    }

    /**
     * 将领域事件转换为MQ消息Map
     */
    @SuppressWarnings("unchecked")
    private Map<String, Object> convertEventToMessage(BaseDomainEvent event) {
        Map<String, Object> message = new HashMap<>();

        // 基础字段
        message.put("eventId", event.getEventId());
        message.put("eventType", event.getClass().getSimpleName());
        message.put("tenantId", event.getTenantId());
        message.put("timestamp", event.getTimestamp());
        message.put("sourceService", event.getSourceService());

        // 将事件对象序列化为JSON再反序列化为Map，确保所有业务字段都被包含
        try {
            String json = objectMapper.writeValueAsString(event);
            Map<String, Object> eventData = objectMapper.readValue(json, Map.class);

            // 合并事件数据到消息中（排除已添加的基础字段）
            for (Map.Entry<String, Object> entry : eventData.entrySet()) {
                if (!message.containsKey(entry.getKey())) {
                    message.put(entry.getKey(), entry.getValue());
                }
            }
        } catch (JsonProcessingException e) {
            log.error("Failed to convert event to message, eventId={}", event.getEventId(), e);
            throw new BusinessException(ErrorCodeEnum.SERIALIZATION_ERROR.getCode(), "序列化事件失败");
        }

        return message;
    }
}
