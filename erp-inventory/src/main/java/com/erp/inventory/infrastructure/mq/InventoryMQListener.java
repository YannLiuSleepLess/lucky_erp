package com.erp.inventory.infrastructure.mq;

import com.erp.common.mq.RabbitMQConstants;
import com.erp.common.tenant.TenantContextHolder;
import com.erp.common.utils.BusinessNoGenerator;
import com.erp.inventory.application.converter.EventConverter;
import com.erp.inventory.application.dto.InboundOrderReqDTO;
import com.erp.inventory.application.service.InboundOrderAppService;
import com.rabbitmq.client.Channel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * 库存微服务RabbitMQ监听器
 * <p>监听采购订单审核通过事件，自动创建入库单</p>
 *
 * @author ERP Team
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class InventoryMQListener {

    private final InboundOrderAppService inboundOrderAppService;
    private final BusinessNoGenerator businessNoGenerator;

    /**
     * 事件处理器映射表
     */
    private final Map<String, Consumer<Map<String, Object>>> eventHandlers = Map.of(
            "PurchaseOrderAuditedEvent", this::handlePurchaseOrderAudited,
            "PurchaseOrderCancelledEvent", this::handlePurchaseOrderCancelled
    );

    /**
     * 监听库存相关领域事件
     * <p>根据事件类型路由到不同的处理方法，使用手动ACK确保消息可靠性</p>
     * <p>重试策略：最多重试3次，超过后进入死信队列</p>
     *
     * @param message     MQ消息
     * @param channel     RabbitMQ通道
     * @param messageBody 消息体
     */
    @RabbitListener(queues = RabbitMQConstants.INVENTORY_QUEUE, ackMode = "MANUAL")
    @SuppressWarnings("unchecked")
    public void handleInventoryEvent(Message message, Channel channel, Map<String, Object> messageBody) {
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        log.info("收到库存队列MQ消息: deliveryTag={}, body={}", deliveryTag, messageBody);

        try {
            // 提取事件类型并路由
            String eventType = (String) messageBody.get("eventType");
            if (eventType == null) {
                log.error("MQ消息缺少eventType字段: {}", messageBody);
                channel.basicAck(deliveryTag, false);
                return;
            }

            // 路由到对应的事件处理器
            Consumer<Map<String, Object>> handler = eventHandlers.get(eventType);
            if (handler != null) {
                handler.accept(messageBody);
            } else {
                log.warn("未知的库存事件类型: {}", eventType);
            }

            // 业务处理成功，手动ACK
            channel.basicAck(deliveryTag, false);
            log.debug("消息处理成功，已ACK: deliveryTag={}", deliveryTag);

        } catch (IOException | RuntimeException e) {
            // 获取重试次数
            Integer retryCount = getRetryCount(message);
            log.error("处理库存队列MQ消息失败: deliveryTag={}, retryCount={}", deliveryTag, retryCount, e);

            try {
                if (retryCount >= 3) {
                    // 超过最大重试次数，拒绝消息并进入死信队列
                    channel.basicNack(deliveryTag, false, false);
                    log.error("消息重试次数已达上限({})，已转入死信队列: deliveryTag={}", retryCount, deliveryTag);
                } else {
                    // 重新入队重试
                    channel.basicNack(deliveryTag, false, true);
                    log.warn("消息已NACK并重新入队，当前重试次数: {}/3, deliveryTag={}", retryCount, deliveryTag);
                }
            } catch (IOException ioException) {
                log.error("NACK消息失败: deliveryTag={}", deliveryTag, ioException);
            }
        } finally {
            TenantContextHolder.clear();
        }
    }

    /**
     * 获取消息重试次数
     *
     * @param message MQ消息
     * @return 重试次数
     */
    private int getRetryCount(Message message) {
        Object xDeathHeader = message.getMessageProperties().getHeader("x-death");
        if (xDeathHeader instanceof List) {
            List<?> deathList = (List<?>) xDeathHeader;
            if (!deathList.isEmpty()) {
                Map<?, ?> deathInfo = (Map<?, ?>) deathList.get(0);
                Object count = deathInfo.get("count");
                if (count instanceof Number) {
                    return ((Number) count).intValue();
                }
            }
        }
        return 0;
    }

    /**
     * 处理采购订单审核通过事件
     * <p>当采购订单审核通过后，自动创建待收货的入库单</p>
     *
     * @param message MQ消息
     */
    private void handlePurchaseOrderAudited(Map<String, Object> message) {
        log.info("收到采购订单审核通过MQ消息: {}", message);

        // 使用转换器将MQ消息转换为DTO
        InboundOrderReqDTO reqDTO = EventConverter.convertPurchaseOrderAuditedToInboundOrderReq(message);

        // 生成入库单号（IN + 日期 + Redis自增序列号）
        reqDTO.setInboundNo(businessNoGenerator.generateInboundNo());

        // 创建入库单
        inboundOrderAppService.createInboundOrder(reqDTO);

        log.info("成功创建入库单，采购订单ID: {}, 入库单号: {}",
                reqDTO.getPurchaseOrderId(), reqDTO.getInboundNo());
    }

    /**
     * 处理采购订单取消事件
     *
     * @param message MQ消息
     */
    private void handlePurchaseOrderCancelled(Map<String, Object> message) {
        log.warn("暂未实现采购订单取消事件处理: {}", message);
        // TODO: 实现采购订单取消后的入库单取消逻辑
    }
}
