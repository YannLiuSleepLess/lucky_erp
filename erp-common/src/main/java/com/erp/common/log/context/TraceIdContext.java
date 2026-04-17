package com.erp.common.log.context;

import com.erp.common.log.constant.LogConstant;
import org.slf4j.MDC;

import java.util.UUID;

/**
 * 全链路追踪ID上下文
 */
public class TraceIdContext {

    private TraceIdContext() {
    }

    /**
     * 生成traceId
     */
    public static String generateTraceId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 16);
    }

    /**
     * 设置traceId到MDC
     */
    public static void setTraceId(String traceId) {
        if (traceId == null || traceId.isEmpty()) {
            traceId = generateTraceId();
        }
        MDC.put(LogConstant.TRACE_ID, traceId);
    }

    /**
     * 获取当前traceId
     */
    public static String getTraceId() {
        return MDC.get(LogConstant.TRACE_ID);
    }

    /**
     * 清除traceId
     */
    public static void clear() {
        MDC.remove(LogConstant.TRACE_ID);
    }

    /**
     * 生成并设置新的traceId
     */
    public static String createAndSet() {
        String traceId = generateTraceId();
        setTraceId(traceId);
        return traceId;
    }
}
