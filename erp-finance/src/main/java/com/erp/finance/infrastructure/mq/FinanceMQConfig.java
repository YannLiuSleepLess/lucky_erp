package com.erp.finance.infrastructure.mq;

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
 * 财务服务RabbitMQ配置
 * 定义财务服务需要的队列和绑定关系
 * <p>统一使用主题交换机，通过精确路由键实现类似直连交换机的功能</p>
 *
 * @author ERP Team
 */
@Configuration
public class FinanceMQConfig {

    /**
     * 创建财务队列（配置死信队列）
     *
     * @return 财务队列
     */
    @Bean
    public Queue financeQueue() {
        Map<String, Object> args = new HashMap<>();
        // 设置死信交换机
        args.put("x-dead-letter-exchange", RabbitMQConstants.EXCHANGE_DEAD_LETTER);
        // 设置死信路由键
        args.put("x-dead-letter-routing-key", RabbitMQConstants.FINANCE_QUEUE);
        // 设置队列最大长度
        args.put("x-max-length", 10000);
        return new Queue(RabbitMQConstants.FINANCE_QUEUE, true, false, false, args);
    }

    /**
     * 绑写入库确认消息到财务队列
     * 入库确认后通知财务模块进行应付账款处理
     * <p>使用主题交换机 + 精确路由键匹配</p>
     *
     * @param financeQueue  财务队列
     * @param topicExchange 主题交换机
     * @return 绑定关系
     */
    @Bean
    public Binding inboundConfirmedToFinanceBinding(@Qualifier("financeQueue") Queue financeQueue,
                                                    TopicExchange topicExchange) {
        return BindingBuilder.bind(financeQueue)
                .to(topicExchange)
                .with(RabbitMQConstants.INBOUND_CONFIRMED_ROUTING_KEY);
    }

    /**
     * 绑写出库确认消息到财务队列
     * 出库确认后通知财务模块进行应收账款处理
     * <p>使用主题交换机 + 精确路由键匹配</p>
     *
     * @param financeQueue  财务队列
     * @param topicExchange 主题交换机
     * @return 绑定关系
     */
    @Bean
    public Binding outboundConfirmedToFinanceBinding(@Qualifier("financeQueue") Queue financeQueue,
                                                     TopicExchange topicExchange) {
        return BindingBuilder.bind(financeQueue)
                .to(topicExchange)
                .with(RabbitMQConstants.OUTBOUND_CONFIRMED_ROUTING_KEY);
    }

    /**
     * 绑定采购订单审核通过事件到财务队列
     * 采购订单审核后通知财务模块创建应付账款
     * <p>使用主题交换机 + 精确路由键匹配</p>
     *
     * @param financeQueue  财务队列
     * @param topicExchange 主题交换机
     * @return 绑定关系
     */
    @Bean
    public Binding purchaseOrderAuditedToFinanceBinding(@Qualifier("financeQueue") Queue financeQueue,
                                                        TopicExchange topicExchange) {
        return BindingBuilder.bind(financeQueue)
                .to(topicExchange)
                .with(RabbitMQConstants.PURCHASE_ORDER_AUDITED_ROUTING_KEY);
    }

    /**
     * 绑定销售订单审核通过事件到财务队列
     * 销售订单审核后通知财务模块创建应收账款
     * <p>使用主题交换机 + 精确路由键匹配</p>
     *
     * @param financeQueue  财务队列
     * @param topicExchange 主题交换机
     * @return 绑定关系
     */
    @Bean
    public Binding saleOrderApprovedToFinanceBinding(@Qualifier("financeQueue") Queue financeQueue,
                                                     TopicExchange topicExchange) {
        return BindingBuilder.bind(financeQueue)
                .to(topicExchange)
                .with(RabbitMQConstants.SALE_ORDER_APPROVED_ROUTING_KEY);
    }
}
