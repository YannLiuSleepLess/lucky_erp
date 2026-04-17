package com.erp.common.log.constant;

/**
 * 日志常量定义
 */
public final class LogConstant {

    private LogConstant() {
    }

    /**
     * MDC中traceId的key
     */
    public static final String TRACE_ID = "traceId";

    /**
     * HTTP Header中traceId的key
     */
    public static final String HEADER_TRACE_ID = "X-Trace-Id";

    /**
     * 敏感字段列表
     */
    public static final String[] SENSITIVE_FIELDS = {
            "password", "passwd", "pwd",
            "token", "accessToken", "refreshToken",
            "secret", "secretKey", "apiKey",
            "creditCard", "cardNo", "idCard",
            "phone", "mobile", "email"
    };

    /**
     * 敏感内容替换符
     */
    public static final String SENSITIVE_MASK = "******";

    /**
     * 日志最大长度限制
     */
    public static final int LOG_MAX_LENGTH = 2000;
}
