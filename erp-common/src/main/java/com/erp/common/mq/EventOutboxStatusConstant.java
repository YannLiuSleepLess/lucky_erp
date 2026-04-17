package com.erp.common.mq;

/**
 * 领域事件发件箱状态常量
 * <p>定义本地消息表的事件发送状态</p>
 *
 * @author ERP Team
 */
public final class EventOutboxStatusConstant {

    private EventOutboxStatusConstant() {
        // 防止实例化
    }

    /**
     * 状态：待发送
     */
    public static final int STATUS_PENDING = 0;

    /**
     * 状态：处理中
     */
    public static final int STATUS_PROCESSING = 1;

    /**
     * 状态：已发送
     */
    public static final int STATUS_SENT = 2;

    /**
     * 状态：失败
     */
    public static final int STATUS_FAILED = 3;
}
