package com.erp.common.log.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 日志配置属性
 */
@Data
@ConfigurationProperties(prefix = "erp.log")
public class LogProperties {

    /**
     * 是否启用日志功能，默认启用
     */
    private boolean enabled = true;

    /**
     * 是否打印请求参数，默认启用
     */
    private boolean printRequestParams = true;

    /**
     * 是否打印响应结果，默认启用
     */
    private boolean printResponse = true;

    /**
     * 是否打印请求头，默认启用
     */
    private boolean printHeaders = true;

    /**
     * 日志最大长度限制
     */
    private int maxLength = 2000;

    /**
     * 慢请求阈值（毫秒），超过此值打印warn日志
     */
    private long slowRequestThreshold = 3000;
}
