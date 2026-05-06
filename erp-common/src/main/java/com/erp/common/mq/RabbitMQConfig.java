package com.erp.common.mq;

import com.erp.common.tenant.TenantContextHolder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

/**
 * RabbitMQ通用配置类
 * 提供所有微服务共享的基础配置
 * <p>
 * 主要功能：
 * - 配置JSON消息转换器
 * - 创建主题交换机（统一使用）
 * - 配置RabbitTemplate及生产者租户拦截器
 * <p>
 * 注意：各业务模块的队列和绑定关系请在对应服务中自行配置
 *
 * @author ERP Team
 */
@Slf4j
@Configuration
@ConditionalOnClass(org.springframework.amqp.rabbit.core.RabbitTemplate.class)
@ConditionalOnProperty(name = "spring.rabbitmq.host")
public class RabbitMQConfig {

    /**
     * 存储未路由消息的标识（用于检测消息是否成功路由）
     */
    private static final Map<String, Boolean> unroutedMessages = new ConcurrentHashMap<>();

    /**
     * 存储消息发送确认的 CompletableFuture（用于同步等待确认结果）
     */
    private static final Map<String, CompletableFuture<Boolean>> messageConfirmFutures = new ConcurrentHashMap<>();

    /**
     * 检查消息是否成功路由到队列
     *
     * @param messageId 消息ID
     * @return true-已路由，false-未路由
     */
    public static boolean isMessageRouted(String messageId) {
        return !unroutedMessages.containsKey(messageId);
    }

    /**
     * 创建消息确认的 CompletableFuture
     *
     * @param messageId 消息ID
     * @return CompletableFuture
     */
    public static CompletableFuture<Boolean> createMessageConfirmFuture(String messageId) {
        CompletableFuture<Boolean> future = new CompletableFuture<>();
        messageConfirmFutures.put(messageId, future);
        return future;
    }

    /**
     * 清理消息确认记录（避免内存泄漏）
     *
     * @param messageId 消息ID
     */
    public static void clearMessageConfirmRecord(String messageId) {
        messageConfirmFutures.remove(messageId);
        unroutedMessages.remove(messageId);
    }

    /**
     * 清理已检查的消息记录（避免内存泄漏）
     *
     * @param messageId 消息ID
     */
    public static void clearMessageRecord(String messageId) {
        unroutedMessages.remove(messageId);
    }

    /**
     * 配置JSON消息转换器
     * 使用Jackson2将对象序列化为JSON格式
     *
     * @return JSON消息转换器
     */
    @Bean
    public MessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    /**
     * 配置RabbitTemplate
     * 设置消息转换器，支持发送和接收JSON格式消息
     * 配置生产者拦截器，自动在消息头中添加租户ID
     * 启用 mandatory 标志和 ReturnCallback，检测未路由的消息
     *
     * @param connectionFactory 连接工厂
     * @param messageConverter  消息转换器
     * @return RabbitTemplate实例
     */
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, MessageConverter messageConverter) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(messageConverter);
        // 配置生产者拦截器，自动添加租户ID到消息头
        rabbitTemplate.setBeforePublishPostProcessors(new TenantMessagePostProcessor());

        // 启用 mandatory 标志：当消息无法路由到队列时，触发 ReturnCallback
        rabbitTemplate.setMandatory(true);

        // 配置 ConfirmCallback：确认消息是否到达交换机
        rabbitTemplate.setConfirmCallback((correlationData, ack, cause) -> {
            if (correlationData != null && correlationData.getId() != null) {
                String messageId = correlationData.getId();
                CompletableFuture<Boolean> future = messageConfirmFutures.get(messageId);

                if (future != null) {
                    if (ack) {
                        log.debug("消息已到达交换机: messageId={}", messageId);
                        future.complete(true);
                    } else {
                        log.error("❌ 消息未到达交换机: messageId={}, cause={}", messageId, cause);
                        future.complete(false);
                    }
                }
            }
        });

        // 配置 ReturnCallback：处理未路由的消息
        rabbitTemplate.setReturnsCallback(returned -> {
            // 从 CorrelationData 中获取消息ID
            String messageId = null;
            if (returned.getMessage().getMessageProperties().getCorrelationId() != null) {
                messageId = returned.getMessage().getMessageProperties().getCorrelationId();
            }

            log.error("⚠️ 消息未路由到任何队列！exchange={}, routingKey={}, messageId={}, replyCode={}, replyText={}",
                    returned.getExchange(),
                    returned.getRoutingKey(),
                    messageId,
                    returned.getReplyCode(),
                    returned.getReplyText());

            // 标记该消息为未路由
            if (messageId != null) {
                unroutedMessages.put(messageId, true);

                // 同时完成对应的 Future（标记为失败）
                CompletableFuture<Boolean> future = messageConfirmFutures.get(messageId);
                if (future != null && !future.isDone()) {
                    future.complete(false);
                }
            }
        });

        return rabbitTemplate;
    }

    /**
     * 创建主题交换机
     * 用于模式匹配和精确路由的消息分发（统一使用此交换机）
     * <p>通过精确的路由键匹配实现类似直连交换机的功能</p>
     *
     * @return 主题交换机
     */
    @Bean
    public TopicExchange topicExchange() {
        return new TopicExchange(RabbitMQConstants.EXCHANGE_TOPIC, true, false);
    }

    /**
     * 创建死信交换机
     * 用于接收处理失败的消息
     *
     * @return 死信交换机
     */
    @Bean
    public TopicExchange deadLetterExchange() {
        return new TopicExchange(RabbitMQConstants.EXCHANGE_DEAD_LETTER, true, false);
    }

    /**
     * 创建库存死信队列
     *
     * @return 库存死信队列
     */
    @Bean
    public Queue inventoryDeadLetterQueue() {
        return new Queue(RabbitMQConstants.DLQ_INVENTORY_QUEUE, true);
    }

    /**
     * 创建采购死信队列
     *
     * @return 采购死信队列
     */
    @Bean
    public Queue purchaseDeadLetterQueue() {
        return new Queue(RabbitMQConstants.DLQ_PURCHASE_QUEUE, true);
    }

    /**
     * 创建销售死信队列
     *
     * @return 销售死信队列
     */
    @Bean
    public Queue saleDeadLetterQueue() {
        return new Queue(RabbitMQConstants.DLQ_SALE_QUEUE, true);
    }

    /**
     * 创建财务死信队列
     *
     * @return 财务死信队列
     */
    @Bean
    public Queue financeDeadLetterQueue() {
        return new Queue(RabbitMQConstants.DLQ_FINANCE_QUEUE, true);
    }

    /**
     * 绑定库存死信队列到死信交换机
     *
     * @param deadLetterQueue    库存死信队列
     * @param deadLetterExchange 死信交换机
     * @return 绑定关系
     */
    @Bean
    public Binding inventoryDeadLetterBinding(@Qualifier("inventoryDeadLetterQueue") Queue deadLetterQueue,
                                              @Qualifier("deadLetterExchange") TopicExchange deadLetterExchange) {
        return BindingBuilder.bind(deadLetterQueue)
                .to(deadLetterExchange)
                .with(RabbitMQConstants.INVENTORY_QUEUE + ".#");
    }

    /**
     * 绑定采购死信队列到死信交换机
     *
     * @param deadLetterQueue    采购死信队列
     * @param deadLetterExchange 死信交换机
     * @return 绑定关系
     */
    @Bean
    public Binding purchaseDeadLetterBinding(@Qualifier("purchaseDeadLetterQueue") Queue deadLetterQueue,
                                             @Qualifier("deadLetterExchange") TopicExchange deadLetterExchange) {
        return BindingBuilder.bind(deadLetterQueue)
                .to(deadLetterExchange)
                .with(RabbitMQConstants.PURCHASE_QUEUE + ".#");
    }

    /**
     * 绑定销售死信队列到死信交换机
     *
     * @param deadLetterQueue    销售死信队列
     * @param deadLetterExchange 死信交换机
     * @return 绑定关系
     */
    @Bean
    public Binding saleDeadLetterBinding(@Qualifier("saleDeadLetterQueue") Queue deadLetterQueue,
                                         @Qualifier("deadLetterExchange") TopicExchange deadLetterExchange) {
        return BindingBuilder.bind(deadLetterQueue)
                .to(deadLetterExchange)
                .with(RabbitMQConstants.SALE_QUEUE + ".#");
    }

    /**
     * 绑定财务死信队列到死信交换机
     *
     * @param deadLetterQueue    财务死信队列
     * @param deadLetterExchange 死信交换机
     * @return 绑定关系
     */
    @Bean
    public Binding financeDeadLetterBinding(@Qualifier("financeDeadLetterQueue") Queue deadLetterQueue,
                                            @Qualifier("deadLetterExchange") TopicExchange deadLetterExchange) {
        return BindingBuilder.bind(deadLetterQueue)
                .to(deadLetterExchange)
                .with(RabbitMQConstants.FINANCE_QUEUE + ".#");
    }

    /**
     * RabbitMQ生产者租户拦截器
     * 自动从租户上下文中获取租户ID并添加到消息头
     */
    private static class TenantMessagePostProcessor implements MessagePostProcessor {
        private static final String TENANT_ID_HEADER = "X-Tenant-Id";

        @Override
        public Message postProcessMessage(Message message) throws AmqpException {
            Long tenantId = TenantContextHolder.getTenantId();
            if (tenantId != null) {
                message.getMessageProperties().setHeader(TENANT_ID_HEADER, String.valueOf(tenantId));
                log.debug("RabbitMQ消息已添加租户ID: {}", tenantId);
            } else {
                log.warn("RabbitMQ消息发送时未找到租户ID，请检查租户上下文是否正确设置");
            }
            return message;
        }
    }

}
