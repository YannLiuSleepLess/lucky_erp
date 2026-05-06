package com.erp.common.mq;

/**
 * RabbitMQ常量定义
 * 定义交换机、队列和路由键的常量
 *
 * @author ERP Team
 */
public final class RabbitMQConstants {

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
    /**
     * 采购订单审核通过路由键
     */
    public static final String PURCHASE_ORDER_AUDITED_ROUTING_KEY = "purchase.order.audited";

    // ==================== 采购相关路由键 ====================
    /**
     * 销售订单审核通过路由键
     */
    public static final String SALE_ORDER_APPROVED_ROUTING_KEY = "sale.order.approved";

    // ==================== 销售相关路由键 ====================
    /**
     * 付款完成路由键
     */
    public static final String PAYMENT_COMPLETED_ROUTING_KEY = "finance.payment.completed";

    // ==================== 财务相关路由键 ====================
    /**
     * 收款完成路由键（应收账款结清）
     */
    public static final String COLLECTION_COMPLETED_ROUTING_KEY = "finance.collection.completed";

    // ==================== 财务相关路由键 ====================
    /**
     * 死信交换机名称
     */
    public static final String EXCHANGE_DEAD_LETTER = "erp.dlx.exchange";

    // ==================== 死信队列相关 ====================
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
    /**
     * 采购订单审核通过事件类型
     */
    public static final String EVENT_PURCHASE_ORDER_AUDITED = "PurchaseOrderAuditedEvent";

    // ==================== 事件类型常量（与领域事件类名保持一致）====================
    /**
     * 销售订单审核通过事件类型
     */
    public static final String EVENT_SALE_ORDER_APPROVED = "SaleOrderApprovedEvent";
    /**
     * 入库确认事件类型
     */
    public static final String EVENT_INBOUND_CONFIRMED = "InboundConfirmedEvent";
    /**
     * 出库确认事件类型
     */
    public static final String EVENT_OUTBOUND_CONFIRMED = "OutboundConfirmedEvent";
    /**
     * 收款完成事件类型（应收账款结清）
     */
    public static final String EVENT_COLLECTION_COMPLETED = "CollectionCompletedEvent";

    /**
     * 私有构造函数，防止实例化
     */
    private RabbitMQConstants() {
        // 防止实例化
    }
}
