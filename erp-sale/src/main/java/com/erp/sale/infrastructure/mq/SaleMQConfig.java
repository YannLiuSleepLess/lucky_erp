package com.erp.sale.infrastructure.mq;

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
 * 销售服务RabbitMQ配置
 * 定义销售服务需要的队列和绑定关系
 * <p>统一使用主题交换机，通过精确路由键实现类似直连交换机的功能</p>
 *
 * @author ERP Team
 */
@Configuration
public class SaleMQConfig {

    /**
     * 创建销售队列（配置死信队列）
     *
     * @return 销售队列
     */
    @Bean
    public Queue saleQueue() {
        Map<String, Object> args = new HashMap<>();
        // 设置死信交换机
        args.put("x-dead-letter-exchange", RabbitMQConstants.EXCHANGE_DEAD_LETTER);
        // 设置死信路由键
        args.put("x-dead-letter-routing-key", RabbitMQConstants.SALE_QUEUE);
        // 设置队列最大长度
        args.put("x-max-length", 10000);
        return new Queue(RabbitMQConstants.SALE_QUEUE, true, false, false, args);
    }

    /**
     * 绑写出库确认消息到销售队列
     * 出库确认后通知销售模块
     * <p>使用主题交换机 + 精确路由键匹配</p>
     *
     * @param saleQueue     销售队列
     * @param topicExchange 主题交换机
     * @return 绑定关系
     */
    @Bean
    public Binding outboundConfirmedToSaleBinding(@Qualifier("saleQueue") Queue saleQueue,
                                                  TopicExchange topicExchange) {
        return BindingBuilder.bind(saleQueue)
                .to(topicExchange)
                .with(RabbitMQConstants.OUTBOUND_CONFIRMED_ROUTING_KEY);
    }

    /**
     * 绑定收款完成事件到销售队列
     * 财务收款完成后通知销售模块更新订单状态
     * <p>使用主题交换机 + 精确路由键匹配</p>
     *
     * @param saleQueue     销售队列
     * @param topicExchange 主题交换机
     * @return 绑定关系
     */
    @Bean
    public Binding collectionCompletedToSaleBinding(@Qualifier("saleQueue") Queue saleQueue,
                                                    TopicExchange topicExchange) {
        return BindingBuilder.bind(saleQueue)
                .to(topicExchange)
                .with(RabbitMQConstants.COLLECTION_COMPLETED_ROUTING_KEY);
    }
}
