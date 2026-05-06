package com.erp.sale.infrastructure.mq;

import com.erp.common.mq.RabbitMQConstants;
import com.erp.common.tenant.TenantContextHolder;
import com.erp.sale.application.service.SaleOrderAppService;
import com.erp.sale.application.service.StockOutAppService;
import com.erp.sale.constant.StockOutStatusConstant;
import com.rabbitmq.client.Channel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * 销售微服务RabbitMQ监听器
 * <p>监听库存出库单确认事件和收款完成事件，更新销售相关状态</p>
 *
 * @author ERP Team
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SaleMQListener {

    private final StockOutAppService stockOutAppService;
    private final SaleOrderAppService saleOrderAppService;

    /**
     * 事件处理器映射表
     */
    private final Map<String, Consumer<Map<String, Object>>> eventHandlers = Map.of(
            RabbitMQConstants.EVENT_OUTBOUND_CONFIRMED, this::handleOutboundConfirmed,
            RabbitMQConstants.EVENT_COLLECTION_COMPLETED, this::handleCollectionCompleted
    );

    /**
     * 监听销售相关领域事件
     * <p>根据事件类型路由到不同的处理方法，使用手动ACK确保消息可靠性</p>
     * <p>重试策略：最多重试3次，超过后进入死信队列</p>
     *
     * @param message     MQ消息
     * @param channel     RabbitMQ通道
     * @param messageBody 消息体
     */
    @RabbitListener(queues = RabbitMQConstants.SALE_QUEUE, ackMode = "MANUAL")
    @SuppressWarnings("unchecked")
    public void handleSaleEvent(Message message, Channel channel, Map<String, Object> messageBody) {
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        log.info("收到销售队列MQ消息: deliveryTag={}, body={}", deliveryTag, messageBody);

        try {
            // 提取事件类型并路由
            String eventType = (String) messageBody.get("eventType");
            if (eventType == null) {
                log.error("MQ消息缺少eventType字段: {}", messageBody);
                channel.basicAck(deliveryTag, false);
                return;
            }

            // 设置租户上下文（从MQ消息中提取tenantId）
            Object tenantIdObj = messageBody.get("tenantId");
            if (tenantIdObj != null) {
                Long tenantId = tenantIdObj instanceof Number
                        ? ((Number) tenantIdObj).longValue()
                        : Long.parseLong(tenantIdObj.toString());
                TenantContextHolder.setTenantId(tenantId);
                log.debug("设置租户上下文: tenantId={}", tenantId);
            } else {
                log.warn("MQ消息中缺少tenantId字段，使用默认租户ID: {}", messageBody);
            }

            // 路由到对应的事件处理器
            Consumer<Map<String, Object>> handler = eventHandlers.get(eventType);
            if (handler != null) {
                handler.accept(messageBody);
            } else {
                log.warn("未知的销售事件类型: {}", eventType);
            }

            // 业务处理成功，手动ACK
            channel.basicAck(deliveryTag, false);
            log.debug("消息处理成功，已ACK: deliveryTag={}", deliveryTag);

        } catch (IOException | RuntimeException e) {
            // 获取重试次数
            Integer retryCount = getRetryCount(message);
            log.error("处理销售队列MQ消息失败: deliveryTag={}, retryCount={}", deliveryTag, retryCount, e);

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
     * 处理出库单确认事件
     * <p>当库存出库单确认后，更新销售出库单状态为已完成，并回填出库时间</p>
     *
     * @param message MQ消息
     */
    private void handleOutboundConfirmed(Map<String, Object> message) {
        log.info("收到库存出库单确认MQ消息: {}", message);

        // 提取出库单ID、销售订单ID和出库时间
        Long outboundOrderId = parseLongValue(message.get("outboundOrderId"));
        Long saleOrderId = parseLongValue(message.get("saleOrderId"));
        String outboundTimeStr = (String) message.get("outboundTime");

        if (outboundOrderId == null || saleOrderId == null) {
            log.error("出库单确认消息缺少必要字段: outboundOrderId={}, saleOrderId={}",
                    outboundOrderId, saleOrderId);
            return;
        }

        // 解析出库时间
        LocalDateTime outboundTime = null;
        if (outboundTimeStr != null && !outboundTimeStr.isEmpty()) {
            try {
                outboundTime = LocalDateTime.parse(outboundTimeStr);
            } catch (DateTimeParseException e) {
                log.warn("无法解析出库时间: {}", outboundTimeStr);
            }
        }

        // 根据销售订单ID查找对应的销售出库单并更新状态为已完成，同时回填出库时间
        stockOutAppService.updateStockOutStatusBySaleOrderId(saleOrderId, StockOutStatusConstant.STATUS_COMPLETED, outboundTime);

        log.info("成功更新销售出库单状态为已完成，销售订单ID: {}, 库存出库单ID: {}, 出库时间: {}",
                saleOrderId, outboundOrderId, outboundTime);
    }

    /**
     * 处理收款完成事件（应收账款结清）
     * <p>当财务微服务确认应收账款全部结清后，更新销售订单的状态为已完成</p>
     *
     * @param messageBody MQ消息
     */
    private void handleCollectionCompleted(Map<String, Object> messageBody) {
        log.info("收到收款完成MQ消息: {}", messageBody);

        // 提取租户ID并设置上下文
        Long tenantId = parseLongValue(messageBody.get("tenantId"));
        if (tenantId == null) {
            log.warn("收款完成事件中租户ID为空");
            return;
        }
        TenantContextHolder.setTenantId(tenantId);

        // 提取事件数据
        Long accountsReceivableId = parseLongValue(messageBody.get("accountsReceivableId"));
        Long saleOrderId = parseLongValue(messageBody.get("saleOrderId"));
        Long customerId = parseLongValue(messageBody.get("customerId"));
        BigDecimal collectionAmount = parseBigDecimalValue(messageBody.get("collectionAmount"));
        String collectionMethod = (String) messageBody.get("collectionMethod");

        log.info("收款完成事件处理：应收账款ID={}, 销售订单ID={}, 客户ID={}, 收款金额={}, 收款方式={}",
                accountsReceivableId, saleOrderId, customerId, collectionAmount, collectionMethod);

        // 调用应用服务完成销售订单
        if (saleOrderId != null) {
            saleOrderAppService.completeOrder(saleOrderId);
        } else {
            log.warn("收款完成事件中销售订单ID为空");
        }
    }

    /**
     * 安全解析 Long 值（兼容 String 和 Number 类型）
     * Jackson 序列化大数字时可能转为 String，需要兼容处理
     *
     * @param value 待解析的值
     * @return Long 值，如果为 null 则返回 null
     */
    private Long parseLongValue(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        if (value instanceof String) {
            try {
                return Long.parseLong((String) value);
            } catch (NumberFormatException e) {
                log.warn("无法解析为 Long: {}", value);
                return null;
            }
        }
        log.warn("不支持的类型: {}", value.getClass().getName());
        return null;
    }

    /**
     * 安全解析 BigDecimal 值（兼容 String 和 Number 类型）
     *
     * @param value 待解析的值
     * @return BigDecimal 值，如果为 null 则返回 null
     */
    private BigDecimal parseBigDecimalValue(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number) {
            return new BigDecimal(value.toString());
        }
        if (value instanceof String) {
            try {
                return new BigDecimal((String) value);
            } catch (NumberFormatException e) {
                log.warn("无法解析为 BigDecimal: {}", value);
                return null;
            }
        }
        log.warn("不支持的类型: {}", value.getClass().getName());
        return null;
    }
}
