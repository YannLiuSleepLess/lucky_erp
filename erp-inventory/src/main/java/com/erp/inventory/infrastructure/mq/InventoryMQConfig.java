package com.erp.inventory.infrastructure.mq;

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
 * 库存服务RabbitMQ配置
 * 定义库存服务需要的队列和绑定关系
 * <p>统一使用主题交换机，通过精确路由键实现类似直连交换机的功能</p>
 *
 * @author ERP Team
 */
@Configuration
public class InventoryMQConfig {

    /**
     * 创建库存队列（配置死信队列）
     *
     * @return 库存队列
     */
    @Bean
    public Queue inventoryQueue() {
        Map<String, Object> args = new HashMap<>();
        // 设置死信交换机
        args.put("x-dead-letter-exchange", RabbitMQConstants.EXCHANGE_DEAD_LETTER);
        // 设置死信路由键（使用原队列名作为路由键）
        args.put("x-dead-letter-routing-key", RabbitMQConstants.INVENTORY_QUEUE);
        // 设置消息最大重试次数（3次）
        args.put("x-max-length", 10000);
        return new Queue(RabbitMQConstants.INVENTORY_QUEUE, true, false, false, args);
    }

    /**
     * 绑定采购订单审核通过事件到库存队列
     * 采购订单审核后通知库存模块创建入库单
     * <p>使用主题交换机 + 精确路由键匹配</p>
     *
     * @param inventoryQueue 库存队列
     * @param topicExchange  主题交换机
     * @return 绑定关系
     */
    @Bean
    public Binding purchaseOrderAuditedToInventoryBinding(@Qualifier("inventoryQueue") Queue inventoryQueue,
                                                          TopicExchange topicExchange) {
        return BindingBuilder.bind(inventoryQueue)
                .to(topicExchange)
                .with(RabbitMQConstants.PURCHASE_ORDER_AUDITED_ROUTING_KEY);
    }

    /**
     * 绑定销售订单审核通过事件到库存队列
     * 销售订单审核后通知库存模块创建出库单
     * <p>使用主题交换机 + 精确路由键匹配</p>
     *
     * @param inventoryQueue 库存队列
     * @param topicExchange  主题交换机
     * @return 绑定关系
     */
    @Bean
    public Binding saleOrderApprovedToInventoryBinding(@Qualifier("inventoryQueue") Queue inventoryQueue,
                                                       TopicExchange topicExchange) {
        return BindingBuilder.bind(inventoryQueue)
                .to(topicExchange)
                .with(RabbitMQConstants.SALE_ORDER_APPROVED_ROUTING_KEY);
    }
}
