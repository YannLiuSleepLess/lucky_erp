package com.erp.common.mq;

import com.erp.common.event.BaseDomainEvent;
import com.erp.common.exception.BusinessException;
import com.erp.common.exception.ErrorCodeEnum;
import com.erp.common.tenant.TenantContextHolder;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * 领域事件 Outbox 处理器
 * 定时扫描本地消息表，将待发送的事件发布到 RabbitMQ
 * <p>
 * 采用"先更新再发送 + 乐观锁"策略，确保多实例环境下不会重复发送
 * <p>
 * 注意：此组件仅在配置了 erp.mq.outbox.enabled=true 的服务中启用
 *
 * @author ERP Team
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnClass(RabbitTemplate.class)
@ConditionalOnProperty(name = "erp.mq.outbox.enabled", havingValue = "true", matchIfMissing = false)
public class EventOutboxProcessor {

    private final EventOutboxRepository outboxRepository;
    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    /**
     * 扫描待发送的事件
     * 使用 fixedDelay 确保上一次执行完成后再开始下一次
     * 生产环境建议配置为 60000（1分钟），根据事件量调整
     */
    @Scheduled(fixedDelayString = "${erp.mq.outbox.scan-interval:60000}")
    public void processPendingEvents() {
        log.debug("开始扫描待发送的领域事件...");

        try {
            // 1. 查询待发送的事件（批量查询，减少数据库压力）
            List<EventOutboxPO> pendingEvents = outboxRepository.findPendingEvents();

            if (pendingEvents.isEmpty()) {
                log.debug("没有待发送的事件");
                return;
            }

            log.info("发现 {} 个待发送的事件", pendingEvents.size());

            // 2. 逐个处理事件
            for (EventOutboxPO outbox : pendingEvents) {
                processSingleEvent(outbox);
            }

        } catch (RuntimeException e) {
            log.error("处理待发送事件时发生异常", e);
        }
    }

    /**
     * 处理单个事件
     *
     * @param outbox 本地消息记录
     */
    private void processSingleEvent(EventOutboxPO outbox) {
        Long id = outbox.getId();
        String eventId = outbox.getEventId();
        Long tenantId = outbox.getTenantId();

        // 1. 先设置租户上下文（确保后续DB操作能正确匹配tenant_id）
        TenantContextHolder.setTenantId(tenantId);

        try {
            // 2. 乐观锁抢占（原子操作）
            boolean claimed = outboxRepository.claimEvent(id);
            if (!claimed) {
                log.debug("事件已被其他实例处理: id={}, eventId={}", id, eventId);
                return;
            }

            log.debug("成功抢占事件: id={}, eventId={}, tenantId={}", id, eventId, tenantId);

            // 3. 反序列化事件对象
            Class<?> eventClass = Class.forName(outbox.getEventType());
            BaseDomainEvent event = (BaseDomainEvent) objectMapper.readValue(
                    outbox.getEventData(), eventClass);

            // 4. 将事件对象转换为Map，添加eventType字段（与DomainEventPublisher保持一致）
            Map<String, Object> messageMap = convertEventToMessage(event);

            // 5. 生成消息ID（用于追踪）
            String messageId = UUID.randomUUID().toString();

            // 6. 创建异步确认 Future
            CompletableFuture<Boolean> confirmFuture =
                    RabbitMQConfig.createMessageConfirmFuture(messageId);

            // 7. 创建 CorrelationData（ConfirmCallback 必需）
            CorrelationData correlationData = new CorrelationData(messageId);

            // 8. 发送到 RabbitMQ（使用主题交换机）
            rabbitTemplate.convertAndSend(
                    RabbitMQConstants.EXCHANGE_TOPIC,
                    outbox.getRoutingKey(),
                    messageMap,
                    correlationData  // ✅ 传入 CorrelationData，ConfirmCallback 才能收到
            );

            // 9. 等待 ConfirmCallback 回调结果（最多等待3秒）
            Boolean confirmed;
            try {
                confirmed = confirmFuture.get(3, TimeUnit.SECONDS);
            } catch (TimeoutException e) {
                log.error("⏰ 消息确认超时: id={}, eventId={}", id, eventId);
                throw new BusinessException(ErrorCodeEnum.MQ_SEND_ERROR.getCode(), "消息确认超时，可能网络异常或RabbitMQ不可用");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.error("❌ 等待消息确认时被中断: id={}, eventId={}", id, eventId, e);
                throw new BusinessException(ErrorCodeEnum.MQ_SEND_ERROR.getCode(), "消息确认被中断");
            } catch (ExecutionException e) {
                log.error("❌ 等待消息确认时发生异常: id={}, eventId={}", id, eventId, e);
                throw new BusinessException(ErrorCodeEnum.MQ_SEND_ERROR.getCode(), "消息确认异常");
            }

            // 10. 检查确认结果
            if (!confirmed) {
                // 消息未到达交换机或未路由到队列，抛出异常触发重试
                String errorMsg = String.format(
                        "消息发送失败！请检查：1)交换机[%s]是否存在 2)队列是否绑定 3)路由键[%s]是否正确",
                        RabbitMQConstants.EXCHANGE_TOPIC,
                        outbox.getRoutingKey()
                );
                log.error(errorMsg + ", id={}, eventId={}", id, eventId);
                throw new BusinessException(ErrorCodeEnum.MQ_SEND_ERROR.getCode(), errorMsg);
            }

            log.debug("✅ 消息发送确认成功: id={}, eventId={}, routingKey={}", id, eventId, outbox.getRoutingKey());

            // 11. 确认发送成功
            outboxRepository.confirmSent(id);
            log.info("事件发送成功: id={}, eventId={}, routingKey={}, tenantId={}",
                    id, eventId, outbox.getRoutingKey(), tenantId);

            // 12. 清理消息记录（避免内存泄漏）
            RabbitMQConfig.clearMessageConfirmRecord(messageId);

        } catch (ClassNotFoundException e) {
            log.error("事件类不存在: eventType={}", outbox.getEventType(), e);
            outboxRepository.resetForRetry(id, "事件类不存在: " + outbox.getEventType());

        } catch (AmqpException e) {
            log.error("AMQP发送失败: id={}, eventId={}", id, eventId, e);
            outboxRepository.resetForRetry(id, "AMQP发送失败: " + e.getMessage());

        } catch (JsonProcessingException e) {
            log.error("事件序列化失败: id={}, eventId={}", id, eventId, e);
            outboxRepository.resetForRetry(id, "事件序列化失败: " + e.getMessage());

        } catch (BusinessException e) {
            log.error("业务异常: id={}, eventId={}, error={}", id, eventId, e.getMsg(), e);
            outboxRepository.resetForRetry(id, e.getMsg());

        } catch (RuntimeException e) {
            log.error("事件发送失败: id={}, eventId={}", id, eventId, e);
            outboxRepository.resetForRetry(id, e.getMessage());

        } finally {
            // 6. 清理租户上下文
            TenantContextHolder.clear();
        }
    }

    /**
     * 将领域事件转换为MQ消息Map
     * 添加 eventType 字段以便消费者进行事件路由
     *
     * @param event 领域事件对象
     * @return 包含 eventType 的消息Map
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
