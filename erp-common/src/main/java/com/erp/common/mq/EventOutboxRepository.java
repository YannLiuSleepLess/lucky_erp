package com.erp.common.mq;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.erp.common.exception.BusinessException;
import com.erp.common.exception.ErrorCodeEnum;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 领域事件本地消息表 Repository
 * 实现 Outbox Pattern，保证 MQ 消息可靠投递
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class EventOutboxRepository extends ServiceImpl<EventOutboxMapper, EventOutboxPO> {

    private static final int MAX_RETRY_COUNT = 10;
    private static final int BATCH_SIZE = 100;

    private final ObjectMapper objectMapper;

    /**
     * 保存事件到本地消息表（与业务操作在同一事务中）
     *
     * @param eventId     事件ID
     * @param eventType   事件类型
     * @param aggregateId 聚合根ID
     * @param event       事件对象
     * @param routingKey  MQ路由键
     * @param tenantId    租户ID
     */
    public void saveEvent(String eventId, String eventType, Long aggregateId,
                          Object event, String routingKey, Long tenantId) {
        try {
            EventOutboxPO outbox = new EventOutboxPO();
            outbox.setEventId(eventId);
            outbox.setEventType(eventType);
            outbox.setAggregateId(aggregateId);
            outbox.setAggregateType(extractAggregateType(eventType));
            outbox.setEventData(objectMapper.writeValueAsString(event));
            outbox.setRoutingKey(routingKey);
            outbox.setTenantId(tenantId);
            outbox.setStatus(EventOutboxStatusConstant.STATUS_PENDING);
            outbox.setRetryCount(0);

            this.save(outbox);
            log.debug("事件已保存到本地消息表: eventId={}, eventType={}", eventId, eventType);

        } catch (JsonProcessingException e) {
            log.error("序列化事件失败: eventId={}", eventId, e);
            throw new BusinessException(ErrorCodeEnum.SERIALIZATION_ERROR.getCode(), "序列化事件失败");
        } catch (DataAccessException e) {
            log.error("保存事件到数据库失败: eventId={}", eventId, e);
            throw new BusinessException(ErrorCodeEnum.DATABASE_ERROR.getCode(), "保存事件失败");
        }
    }

    /**
     * 查询待发送的事件
     *
     * @return 待发送的事件列表
     */
    public List<EventOutboxPO> findPendingEvents() {
        return getBaseMapper().findPendingEvents(EventOutboxStatusConstant.STATUS_PENDING, BATCH_SIZE);
    }

    /**
     * 乐观锁抢占事件
     *
     * @param id 事件ID
     * @return 是否抢占成功
     */
    public boolean claimEvent(Long id) {
        int affectedRows = getBaseMapper().claimEvent(id,
                EventOutboxStatusConstant.STATUS_PENDING,
                EventOutboxStatusConstant.STATUS_PROCESSING);
        return affectedRows > 0;
    }

    /**
     * 确认事件已发送
     *
     * @param id 事件ID
     */
    public void confirmSent(Long id) {
        int affectedRows = getBaseMapper().confirmSent(id,
                EventOutboxStatusConstant.STATUS_PROCESSING,
                EventOutboxStatusConstant.STATUS_SENT);

        if (affectedRows == 0) {
            log.warn("确认事件发送状态失败，可能已被其他实例处理: id={}", id);
        }
    }

    /**
     * 重置事件状态以便重试
     *
     * @param id           事件ID
     * @param errorMessage 错误信息
     */
    public void resetForRetry(Long id, String errorMessage) {
        EventOutboxPO outbox = this.getById(id);
        if (outbox == null) {
            log.warn("事件不存在: id={}", id);
            return;
        }

        // 检查是否超过最大重试次数
        if (outbox.getRetryCount() != null && outbox.getRetryCount() >= MAX_RETRY_COUNT) {
            markAsPermanentFailed(id, errorMessage);
            log.error("事件超过最大重试次数({})，标记为永久失败: id={}, eventId={}",
                    MAX_RETRY_COUNT, id, outbox.getEventId());
            return;
        }

        int affectedRows = getBaseMapper().resetForRetry(id,
                EventOutboxStatusConstant.STATUS_PROCESSING,
                EventOutboxStatusConstant.STATUS_PENDING,
                truncateErrorMessage(errorMessage));

        if (affectedRows == 0) {
            log.warn("重置事件状态失败: id={}", id);
        }
    }

    /**
     * 标记事件为永久失败
     *
     * @param id           事件ID
     * @param errorMessage 错误信息
     */
    private void markAsPermanentFailed(Long id, String errorMessage) {
        getBaseMapper().markAsPermanentFailed(id,
                EventOutboxStatusConstant.STATUS_FAILED,
                truncateErrorMessage(errorMessage));
    }

    /**
     * 从事件类型提取聚合根类型
     * 例如：com.erp.purchase.domain.event.PurchaseOrderApprovedEvent -> PurchaseOrder
     *
     * @param eventType 事件类型
     * @return 聚合根类型
     */
    private String extractAggregateType(String eventType) {
        String simpleName = eventType.substring(eventType.lastIndexOf('.') + 1);
        // 移除 "Event" 后缀
        if (simpleName.endsWith("Event")) {
            return simpleName.substring(0, simpleName.length() - 5);
        }
        return simpleName;
    }

    /**
     * 截断错误信息，避免数据库字段溢出
     *
     * @param errorMessage 原始错误信息
     * @return 截断后的错误信息
     */
    private String truncateErrorMessage(String errorMessage) {
        if (errorMessage == null) {
            return null;
        }
        return errorMessage.length() > 500 ? errorMessage.substring(0, 500) : errorMessage;
    }
}
