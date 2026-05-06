package com.erp.common.tenant;

import com.erp.common.exception.BusinessException;
import com.erp.common.exception.ErrorCodeEnum;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.amqp.core.Message;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * MQ 消费者租户上下文切面
 * 自动从消息头中提取租户自定义ID并设置到上下文中
 * 确保消息处理完成后（包括异常情况）清理上下文
 */
@Slf4j
@Aspect
@Component
public class TenantMessageConsumerAspect {

    private static final String TENANT_ID_HEADER = "X-Tenant-Id";

    /**
     * 拦截所有 @RabbitListener 注解的方法
     */
    @Around("@annotation(org.springframework.amqp.rabbit.annotation.RabbitListener)")
    public Object aroundRabbitListener(ProceedingJoinPoint joinPoint) throws Throwable {
        Long tenantId = extractTenantIdFromMessage(joinPoint.getArgs());

        if (tenantId != null) {
            log.debug("RabbitMQ 消费者设置租户ID: {}, 方法: {}", tenantId, joinPoint.getSignature());
            return executeWithTenantCleanup(tenantId, joinPoint);
        } else {
            // 检查是否是强制要求租户ID的队列
            String queueName = extractQueueName(joinPoint);
            if (isMandatoryTenantQueue(queueName)) {
                log.error("队列 {} 的消息缺少租户ID，拒绝处理", queueName);
                throw new BusinessException(ErrorCodeEnum.VALIDATION_ERROR);
            }

            log.warn("RabbitMQ 消息中未找到租户ID, 方法: {}", joinPoint.getSignature());
            return executeWithTenantCleanup(null, joinPoint);
        }
    }

    /**
     * 拦截所有 @KafkaListener 注解的方法
     */
    @Around("@annotation(org.springframework.kafka.annotation.KafkaListener)")
    public Object aroundKafkaListener(ProceedingJoinPoint joinPoint) throws Throwable {
        Long tenantId = extractTenantIdFromMessage(joinPoint.getArgs());

        if (tenantId != null) {
            log.debug("Kafka 消费者设置租户ID: {}, 方法: {}", tenantId, joinPoint.getSignature());
            return executeWithTenantCleanup(tenantId, joinPoint);
        } else {
            log.warn("Kafka 消息中未找到租户ID, 方法: {}", joinPoint.getSignature());
            return executeWithTenantCleanup(null, joinPoint);
        }
    }

    /**
     * 带租户上下文清理的执行方法
     * 确保无论是否发生异常都会清理上下文
     */
    private Object executeWithTenantCleanup(Long tenantId, ProceedingJoinPoint joinPoint) throws Throwable {
        try {
            if (tenantId != null) {
                TenantContextHolder.setTenantId(tenantId);
            }
            return joinPoint.proceed();
        } catch (Throwable e) {
            log.error("MQ 消息处理失败, 租户ID: {}, 方法: {}", tenantId, joinPoint.getSignature(), e);
            throw e;
        } finally {
            try {
                TenantContextHolder.clear();
                log.debug("MQ 消息处理完成，清理租户上下文, 租户ID: {}", tenantId);
            } catch (IllegalStateException e) {
                log.debug("清理租户上下文时不在Web请求上下文中");
            }
        }
    }

    /**
     * 从消息中提取租户ID（优先从消息头）
     */
    private Long extractTenantIdFromMessage(Object[] args) {
        if (args == null || args.length == 0) {
            return null;
        }

        for (Object arg : args) {
            // 1. 优先从 Spring Messaging Message 的头中提取
            if (arg instanceof org.springframework.messaging.Message) {
                org.springframework.messaging.Message<?> msg = (org.springframework.messaging.Message<?>) arg;
                Long tenantId = TenantMessageUtils.extractTenantId(msg.getHeaders());
                if (tenantId != null) {
                    return tenantId;
                }
            }

            // 2. 从 RabbitMQ Message 对象提取
            if (arg instanceof Message) {
                Long tenantId = TenantMessageUtils.extractTenantId((Message) arg);
                if (tenantId != null) {
                    return tenantId;
                }
            }

            // 3. 从 Map 类型提取
            if (arg instanceof Map) {
                @SuppressWarnings("unchecked")
                Long tenantId = TenantMessageUtils.extractTenantId((Map<String, Object>) arg);
                if (tenantId != null) {
                    return tenantId;
                }
            }
        }
        return null;
    }

    /**
     * 提取队列名称
     */
    private String extractQueueName(ProceedingJoinPoint joinPoint) {
        // 可以从注解或参数中提取队列名称
        // 这里简化处理，实际项目中可以根据需要实现
        return joinPoint.getSignature().toShortString();
    }

    /**
     * 判断是否是强制要求租户ID的队列
     * 可以从配置中读取，这里硬编码示例
     */
    private boolean isMandatoryTenantQueue(String queueName) {
        if (queueName == null) {
            return false;
        }
        // 关键业务队列必须包含租户ID
        return queueName.contains("order.") ||
                queueName.contains("inventory.") ||
                queueName.contains("finance.") ||
                queueName.contains("payment.");
    }
}
