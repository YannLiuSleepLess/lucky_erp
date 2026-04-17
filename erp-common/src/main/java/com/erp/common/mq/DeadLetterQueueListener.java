package com.erp.common.mq;

import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * 死信队列监听器
 * 统一处理所有进入死信队列的消息，记录日志并告警
 * <p>
 * 消息进入死信队列的场景：
 * 1. 消息被拒绝（basicReject/basicNack）且 requeue=false
 * 2. 消息TTL过期
 * 3. 队列达到最大长度
 *
 * @author ERP Team
 */
@Slf4j
@Component
@ConditionalOnClass(RabbitTemplate.class)
public class DeadLetterQueueListener {

    /**
     * 监听库存死信队列
     */
    @RabbitListener(queues = RabbitMQConstants.DLQ_INVENTORY_QUEUE)
    public void handleInventoryDeadLetter(Message message, Channel channel) {
        handleDeadLetter(message, channel, "inventory");
    }

    /**
     * 监听采购死信队列
     */
    @RabbitListener(queues = RabbitMQConstants.DLQ_PURCHASE_QUEUE)
    public void handlePurchaseDeadLetter(Message message, Channel channel) {
        handleDeadLetter(message, channel, "purchase");
    }

    /**
     * 监听销售死信队列
     */
    @RabbitListener(queues = RabbitMQConstants.DLQ_SALE_QUEUE)
    public void handleSaleDeadLetter(Message message, Channel channel) {
        handleDeadLetter(message, channel, "sale");
    }

    /**
     * 监听财务死信队列
     */
    @RabbitListener(queues = RabbitMQConstants.DLQ_FINANCE_QUEUE)
    public void handleFinanceDeadLetter(Message message, Channel channel) {
        handleDeadLetter(message, channel, "finance");
    }

    /**
     * 统一处理死信消息
     *
     * @param message   死信消息
     * @param channel   通道
     * @param queueType 队列类型（inventory/purchase/sale/finance）
     */
    private void handleDeadLetter(Message message, Channel channel, String queueType) {
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        String messageId = message.getMessageProperties().getMessageId();
        String routingKey = message.getMessageProperties().getReceivedRoutingKey();
        String exchange = message.getMessageProperties().getReceivedExchange();

        // 提取消息内容（用于日志）
        String messageBody = new String(message.getBody(), StandardCharsets.UTF_8);
        if (messageBody.length() > 500) {
            messageBody = messageBody.substring(0, 500) + "...";
        }

        log.error("❌ 收到死信消息！queueType={}, messageId={}, routingKey={}, exchange={}, body={}",
                queueType, messageId, routingKey, exchange, messageBody);

        // 提取租户ID（如果存在）
        Object tenantId = message.getMessageProperties().getHeader("X-Tenant-Id");
        if (tenantId != null) {
            log.error("死信消息所属租户: tenantId={}", tenantId);
        }

        // 提取原始错误信息（如果存在）
        Object xDeath = message.getMessageProperties().getHeader("x-death");
        if (xDeath != null) {
            log.error("死信原因: x-death={}", xDeath);
        }

        try {
            // ACK确认，避免消息重复消费
            channel.basicAck(deliveryTag, false);
            log.debug("死信消息已ACK: deliveryTag={}, queueType={}", deliveryTag, queueType);
        } catch (IOException e) {
            log.error("ACK死信消息失败: deliveryTag={}, queueType={}", deliveryTag, queueType, e);
        }

        // TODO: 这里可以集成告警系统（如钉钉、企业微信、邮件等）
        // alertService.sendAlert("死信队列告警", buildAlertMessage(queueType, messageId, routingKey));
    }

    /**
     * 构建告警消息
     *
     * @param queueType  队列类型
     * @param messageId  消息ID
     * @param routingKey 路由键
     * @return 告警消息内容
     */
    private String buildAlertMessage(String queueType, String messageId, String routingKey) {
        return String.format(
                "【死信队列告警】\n" +
                        "队列类型: %s\n" +
                        "消息ID: %s\n" +
                        "路由键: %s\n" +
                        "时间: %s\n" +
                        "请及时排查处理！",
                queueType, messageId, routingKey, java.time.LocalDateTime.now()
        );
    }
}
