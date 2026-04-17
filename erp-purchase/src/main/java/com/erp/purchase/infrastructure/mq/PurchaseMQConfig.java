package com.erp.purchase.infrastructure.mq;

import com.erp.common.mq.RabbitMQConstants;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

/**
 * 采购服务RabbitMQ配置
 * 定义采购服务需要的队列和绑定关系
 * <p>统一使用主题交换机，通过精确路由键实现类似直连交换机的功能</p>
 *
 * @author ERP Team
 */
@Configuration
public class PurchaseMQConfig {

    /**
     * 创建采购队列（配置死信队列）
     *
     * @return 采购队列
     */
    @Bean
    public Queue purchaseQueue() {
        Map<String, Object> args = new HashMap<>();
        // 设置死信交换机
        args.put("x-dead-letter-exchange", RabbitMQConstants.EXCHANGE_DEAD_LETTER);
        // 设置死信路由键
        args.put("x-dead-letter-routing-key", RabbitMQConstants.PURCHASE_QUEUE);
        // 设置队列最大长度
        args.put("x-max-length", 10000);
        return new Queue(RabbitMQConstants.PURCHASE_QUEUE, true, false, false, args);
    }

    /**
     * 绑写入库确认消息到采购队列
     * 入库确认后通知采购模块
     * <p>使用主题交换机 + 精确路由键匹配</p>
     *
     * @param purchaseQueue 采购队列
     * @param topicExchange 主题交换机
     * @return 绑定关系
     */
    @Bean
    public Binding inboundConfirmedToPurchaseBinding(@Qualifier("purchaseQueue") Queue purchaseQueue,
                                                     TopicExchange topicExchange) {
        return BindingBuilder.bind(purchaseQueue)
                .to(topicExchange)
                .with(RabbitMQConstants.INBOUND_CONFIRMED_ROUTING_KEY);
    }

    /**
     * 绑写库存低水位预警到采购队列
     * 库存不足时自动触发采购申请
     * <p>使用主题交换机 + 精确路由键匹配</p>
     *
     * @param purchaseQueue 采购队列
     * @param topicExchange 主题交换机
     * @return 绑定关系
     */
    @Bean
    public Binding inventoryLowWarningBinding(@Qualifier("purchaseQueue") Queue purchaseQueue, TopicExchange topicExchange) {
        return BindingBuilder.bind(purchaseQueue)
                .to(topicExchange)
                .with(RabbitMQConstants.INVENTORY_LOW_WARNING_ROUTING_KEY);
    }

    /**
     * 绑定付款完成事件到采购队列
     * 财务付款完成后通知采购模块更新订单付款状态
     * <p>使用主题交换机 + 精确路由键匹配</p>
     *
     * @param purchaseQueue 采购队列
     * @param topicExchange 主题交换机
     * @return 绑定关系
     */
    @Bean
    public Binding paymentCompletedToPurchaseBinding(@Qualifier("purchaseQueue") Queue purchaseQueue,
                                                     TopicExchange topicExchange) {
        return BindingBuilder.bind(purchaseQueue)
                .to(topicExchange)
                .with(RabbitMQConstants.PAYMENT_COMPLETED_ROUTING_KEY);
    }
}
