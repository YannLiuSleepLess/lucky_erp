package com.erp.common.event;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 领域事件基类（基于MQ）
 * <p>所有领域事件应继承此类，用于实现分布式微服务间的事件驱动通信</p>
 * <p>
 * 主要功能：
 * - 提供唯一事件ID（eventId），用于事件追踪和幂等性控制
 * - 记录事件发生时间（timestamp）
 * - 支持多租户隔离（tenantId）
 * - 标识事件来源服务（sourceService）
 *
 * @author ERP Team
 */
@Getter
@Setter
public abstract class BaseDomainEvent implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 事件唯一标识符
     * 使用UUID生成，用于事件追踪和幂等性控制
     */
    private String eventId;

    /**
     * 事件发生时间
     */
    private LocalDateTime timestamp;

    /**
     * 租户ID
     * 用于多租户环境下的事件隔离
     */
    private Long tenantId;

    /**
     * 事件来源服务名称
     * 标识事件是由哪个微服务发布的（如：erp-purchase、erp-inventory）
     */
    private String sourceService;

    /**
     * 无参构造函数
     * 初始化事件ID、发生时间和默认来源服务
     */
    protected BaseDomainEvent() {
        this.eventId = UUID.randomUUID().toString();
        this.timestamp = LocalDateTime.now();
        this.sourceService = "erp-unknown";
    }

    /**
     * 带租户ID的构造函数
     *
     * @param tenantId 租户ID
     */
    protected BaseDomainEvent(Long tenantId) {
        this();
        this.tenantId = tenantId;
    }

    /**
     * 带租户ID和来源服务的构造函数
     *
     * @param tenantId      租户ID
     * @param sourceService 来源服务名称
     */
    protected BaseDomainEvent(Long tenantId, String sourceService) {
        this();
        this.tenantId = tenantId;
        this.sourceService = sourceService;
    }
}
