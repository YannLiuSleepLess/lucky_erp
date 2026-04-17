package com.erp.common.tenant;

import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.messaging.MessageHeaders;

import java.util.Map;

/**
 * 租户消息工具类
 * 提供消息构建和租户ID提取的工具方法
 * <p>
 * 主要功能：
 * - 构建包含租户ID的RabbitMQ消息
 * - 构建包含租户ID的Kafka消息头
 * - 从各种消息类型中提取租户ID
 *
 * @author ERP Team
 */
public class TenantMessageUtils {

    private static final String TENANT_ID_HEADER = "X-Tenant-Id";

    private TenantMessageUtils() {
    }

    /**
     * 构建RabbitMQ消息
     * 自动从租户上下文中获取租户ID并添加到消息头
     *
     * @param payload 消息负载
     * @return RabbitMQ消息对象
     */
    public static Message buildRabbitMessage(Object payload) {
        Long tenantId = TenantContextHolder.getTenantId();
        MessageBuilder builder = MessageBuilder.withBody(payload.toString().getBytes());
        if (tenantId != null) {
            builder.setHeader(TENANT_ID_HEADER, String.valueOf(tenantId));
        }
        return builder.build();
    }

    /**
     * 构建Kafka消息头
     * 自动从租户上下文中获取租户ID并添加到消息头
     *
     * @return 包含租户ID的消息头Map
     */
    public static Map<String, Object> buildKafkaHeaders() {
        Long tenantId = TenantContextHolder.getTenantId();
        return Map.of(TENANT_ID_HEADER, tenantId != null ? String.valueOf(tenantId) : null);
    }

    /**
     * 从RabbitMQ消息中提取租户ID
     *
     * @param message RabbitMQ消息对象
     * @return 租户ID，如果不存在则返回null
     */
    public static Long extractTenantId(Message message) {
        MessageProperties properties = message.getMessageProperties();
        Object tenantIdObj = properties.getHeaders().get(TENANT_ID_HEADER);
        if (tenantIdObj == null) {
            return null;
        }
        try {
            return Long.parseLong(tenantIdObj.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * 从Spring Messaging消息头中提取租户ID
     *
     * @param headers 消息头
     * @return 租户ID，如果不存在则返回null
     */
    public static Long extractTenantId(MessageHeaders headers) {
        Object tenantIdObj = headers.get(TENANT_ID_HEADER);
        if (tenantIdObj == null) {
            return null;
        }
        try {
            return Long.parseLong(tenantIdObj.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * 从Map中提取租户ID
     * <p>优先从消息头 X-Tenant-Id 提取，如果不存在则尝试从消息体的 tenantId 字段提取</p>
     *
     * @param headers 消息头Map或消息体Map
     * @return 租户ID，如果不存在则返回null
     */
    public static Long extractTenantId(Map<String, Object> headers) {
        // 1. 优先从消息头提取
        Object tenantIdObj = headers.get(TENANT_ID_HEADER);

        // 2. 如果消息头没有，尝试从消息体字段提取（Outbox模式）
        if (tenantIdObj == null) {
            tenantIdObj = headers.get("tenantId");
        }

        if (tenantIdObj == null) {
            return null;
        }

        try {
            // 兼容 Number 和 String 类型
            if (tenantIdObj instanceof Number) {
                return ((Number) tenantIdObj).longValue();
            }
            return Long.parseLong(tenantIdObj.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }


}
