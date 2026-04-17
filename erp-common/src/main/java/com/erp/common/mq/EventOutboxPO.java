package com.erp.common.mq;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.erp.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.apache.ibatis.type.JdbcType;

import java.time.LocalDateTime;

/**
 * 领域事件本地消息表（Outbox Pattern）
 * 用于保证 MQ 消息的可靠投递
 *
 * @author ERP Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("domain_event_outbox")
public class EventOutboxPO extends BaseEntity {

    /**
     * 事件唯一ID（幂等性保证）
     */
    @TableField("event_id")
    private String eventId;

    /**
     * 事件类型（完整类名）
     */
    @TableField("event_type")
    private String eventType;

    /**
     * 聚合根ID
     */
    @TableField("aggregate_id")
    private Long aggregateId;

    /**
     * 聚合根类型
     */
    @TableField("aggregate_type")
    private String aggregateType;

    /**
     * 事件数据（JSON序列化）
     */
    @TableField(value = "event_data", jdbcType = JdbcType.OTHER)
    private String eventData;

    /**
     * MQ路由键
     */
    @TableField("routing_key")
    private String routingKey;

    /**
     * 状态：0-待发送 1-处理中 2-已发送 3-失败
     */
    private Integer status;

    /**
     * 重试次数
     */
    @TableField("retry_count")
    private Integer retryCount;

    /**
     * 错误信息
     */
    @TableField("error_message")
    private String errorMessage;

    /**
     * 发送成功时间
     */
    @TableField("sent_at")
    private LocalDateTime sentAt;
}
