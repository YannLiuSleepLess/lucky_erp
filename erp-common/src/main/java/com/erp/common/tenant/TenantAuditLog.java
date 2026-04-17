package com.erp.common.tenant;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 租户审计日志
 * 记录租户访问的关键信息，用于安全审计和问题排查
 */
@Data
@Builder
public class TenantAuditLog {

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户名
     */
    private String username;

    /**
     * 租户ID
     */
    private Long tenantId;

    /**
     * 请求URI
     */
    private String requestUri;

    /**
     * HTTP方法
     */
    private String httpMethod;

    /**
     * IP地址
     */
    private String ipAddress;

    /**
     * 访问时间
     */
    private LocalDateTime accessTime;

    /**
     * User-Agent
     */
    private String userAgent;

    /**
     * 响应状态码
     */
    private Integer responseStatus;

    /**
     * 执行耗时（毫秒）
     */
    private Long executionTime;

    /**
     * 业务模块
     */
    private String module;

    /**
     * 操作描述
     */
    private String operation;
}
