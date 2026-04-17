package com.erp.common.mq;

/**
 * RabbitMQ常量定义
 * 定义交换机、队列和路由键的常量
 *
 * @author ERP Team
 */
public final class RabbitMQConstants {

    /**
     * 私有构造函数，防止实例化
     */
    private RabbitMQConstants() {
        // 防止实例化
    }

    /**
     * 主题交换机名称
     * 用于模式匹配和精确路由的消息分发（统一使用此交换机）
     */
    public static final String EXCHANGE_TOPIC = "erp.topic.exchange";

    /**
     * 库存队列名称
     */
    public static final String INVENTORY_QUEUE = "erp.inventory.queue";

    /**
     * 采购队列名称
     */
    public static final String PURCHASE_QUEUE = "erp.purchase.queue";

    /**
     * 销售队列名称
     */
    public static final String SALE_QUEUE = "erp.sale.queue";

    /**
     * 财务队列名称
     */
    public static final String FINANCE_QUEUE = "erp.finance.queue";

    /**
     * 入库确认路由键
     */
    public static final String INBOUND_CONFIRMED_ROUTING_KEY = "inventory.inbound.confirmed";

    /**
     * 出库确认路由键
     */
    public static final String OUTBOUND_CONFIRMED_ROUTING_KEY = "inventory.outbound.confirmed";

    /**
     * 调拨完成路由键
     */
    public static final String TRANSFER_COMPLETED_ROUTING_KEY = "inventory.transfer.completed";

    /**
     * 盘点完成路由键
     */
    public static final String INVENTORY_CHECK_COMPLETED_ROUTING_KEY = "inventory.check.completed";

    /**
     * 库存低水位预警路由键
     */
    public static final String INVENTORY_LOW_WARNING_ROUTING_KEY = "inventory.low.warning";

    // ==================== 采购相关路由键 ====================

    /**
     * 采购订单审核通过路由键
     */
    public static final String PURCHASE_ORDER_AUDITED_ROUTING_KEY = "purchase.order.audited";

    // ==================== 销售相关路由键 ====================

    /**
     * 销售订单审核通过路由键
     */
    public static final String SALE_ORDER_APPROVED_ROUTING_KEY = "sale.order.approved";

    // ==================== 财务相关路由键 ====================

    /**
     * 付款完成路由键
     */
    public static final String PAYMENT_COMPLETED_ROUTING_KEY = "finance.payment.completed";

    // ==================== 死信队列相关 ====================

    /**
     * 死信交换机名称
     */
    public static final String EXCHANGE_DEAD_LETTER = "erp.dlx.exchange";

    /**
     * 库存死信队列名称
     */
    public static final String DLQ_INVENTORY_QUEUE = "erp.inventory.dlq";

    /**
     * 采购死信队列名称
     */
    public static final String DLQ_PURCHASE_QUEUE = "erp.purchase.dlq";

    /**
     * 销售死信队列名称
     */
    public static final String DLQ_SALE_QUEUE = "erp.sale.dlq";

    /**
     * 财务死信队列名称
     */
    public static final String DLQ_FINANCE_QUEUE = "erp.finance.dlq";
}
