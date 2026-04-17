package com.erp.common.mq;

import com.erp.common.event.BaseDomainEvent;
import com.erp.common.tenant.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * 事件消息发布器
 * 负责将领域事件保存到本地消息表（Outbox Pattern）
 * <p>
 * 主要功能：
 * - 将领域事件持久化到本地消息表（与业务操作在同一事务中）
 * - 由定时任务异步扫描并发送到 RabbitMQ
 * - 保证消息的可靠投递和最终一致性
 *
 * @author ERP Team
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class EventMessagePublisher {

    private final EventOutboxRepository outboxRepository;

    /**
     * 发布事件到本地消息表（Outbox Pattern）
     * 事件会与业务操作在同一事务中持久化，由定时任务异步发送到 MQ
     *
     * @param event      要发布的领域事件
     * @param routingKey 路由键，用于消息路由
     */
    @Transactional
    public void publish(BaseDomainEvent event, String routingKey) {
        Long tenantId = TenantContextHolder.getTenantId();
        if (tenantId == null) {
            log.warn("租户上下文为空，事件可能无法正确隔离: eventId={}", event.getEventId());
        }

        // 保存事件到本地消息表（与业务操作在同一事务中）
        outboxRepository.saveEvent(
                event.getEventId(),
                event.getClass().getName(),
                extractAggregateId(event),
                event,
                routingKey,
                tenantId != null ? tenantId : 0L
        );

        log.info("事件已保存到本地消息表: eventId={}, routingKey={}, tenantId={}",
                event.getEventId(), routingKey, tenantId);
    }

    /**
     * 从事件中提取聚合根ID
     * 默认尝试通过反射获取 aggregateId 字段
     *
     * @param event 领域事件
     * @return 聚合根ID，如果无法提取则返回 0
     */
    private Long extractAggregateId(BaseDomainEvent event) {
        try {
            // 尝试通过反射获取 aggregateId 字段
            java.lang.reflect.Field field = event.getClass().getDeclaredField("aggregateId");
            field.setAccessible(true);
            Object value = field.get(event);
            return value != null ? ((Number) value).longValue() : 0L;
        } catch (NoSuchFieldException | IllegalAccessException e) {
            log.debug("无法从事件中提取聚合根ID: {}", event.getClass().getSimpleName());
            return 0L;
        }
    }
}
