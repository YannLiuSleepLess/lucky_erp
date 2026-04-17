package com.erp.common.tenant;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;

/**
 * 租户审计日志切面
 * 自动记录租户访问日志，用于安全审计和问题排查
 * <p>
 * 通过配置 erp.tenant.audit.enabled=true 启用
 */
@Slf4j
@Aspect
@Component
@ConditionalOnProperty(name = "erp.tenant.audit.enabled", havingValue = "true", matchIfMissing = false)
public class TenantAuditAspect {

    /**
     * 拦截所有Controller层的请求
     */
    @Around("@within(org.springframework.web.bind.annotation.RestController) || " +
            "@within(org.springframework.stereotype.Controller)")
    public Object auditTenantAccess(ProceedingJoinPoint joinPoint) throws Throwable {
        Long startTime = System.currentTimeMillis();
        Long tenantId = TenantContextHolder.getTenantId();

        // 只记录有租户ID的请求
        if (tenantId == null) {
            return joinPoint.proceed();
        }

        HttpServletRequest request = getCurrentHttpRequest();
        if (request == null) {
            return joinPoint.proceed();
        }

        // 构建审计日志
        TenantAuditLog auditLog = TenantAuditLog.builder()
                .tenantId(tenantId)
                .userId(getCurrentUserId())
                .username(getCurrentUsername())
                .requestUri(request.getRequestURI())
                .httpMethod(request.getMethod())
                .ipAddress(getClientIp(request))
                .accessTime(LocalDateTime.now())
                .userAgent(request.getHeader("User-Agent"))
                .module(extractModule(request.getRequestURI()))
                .operation(extractOperation(joinPoint))
                .build();

        try {
            // 执行目标方法
            Object result = joinPoint.proceed();

            // 记录成功
            auditLog.setExecutionTime(System.currentTimeMillis() - startTime);
            auditLog.setResponseStatus(200);
            asyncSaveAuditLog(auditLog);

            return result;
        } catch (Throwable e) {
            // 记录异常
            auditLog.setExecutionTime(System.currentTimeMillis() - startTime);
            auditLog.setResponseStatus(500);
            asyncSaveAuditLog(auditLog);

            log.error("租户访问异常, tenantId: {}, uri: {}", tenantId, request.getRequestURI(), e);
            throw e;
        }
    }

    /**
     * 异步保存审计日志
     * 实际项目中可以发送到MQ、写入数据库或ELK等
     */
    protected void asyncSaveAuditLog(TenantAuditLog auditLog) {
        // TODO: 根据实际需求实现持久化逻辑
        // 选项1：写入数据库
        // 选项2：发送到MQ（RabbitMQ/Kafka）
        // 选项3：输出到日志文件（用于ELK收集）

        // 当前实现：输出到日志，方便ELK收集
        log.info("TENANT_AUDIT|userId:{}|username:{}|tenantId:{}|uri:{}|method:{}|ip:{}|status:{}|time:{}ms|module:{}|operation:{}",
                auditLog.getUserId(),
                auditLog.getUsername(),
                auditLog.getTenantId(),
                auditLog.getRequestUri(),
                auditLog.getHttpMethod(),
                auditLog.getIpAddress(),
                auditLog.getResponseStatus(),
                auditLog.getExecutionTime(),
                auditLog.getModule(),
                auditLog.getOperation()
        );
    }

    /**
     * 获取当前HTTP请求
     */
    private HttpServletRequest getCurrentHttpRequest() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            return attributes != null ? attributes.getRequest() : null;
        } catch (IllegalStateException e) {
            log.debug("获取HTTP请求失败，不在Web请求上下文中");
            return null;
        }
    }

    /**
     * 获取当前用户ID
     * 可以从SecurityContext或JWT中获取
     */
    private Long getCurrentUserId() {
        // TODO: 从SecurityContext或JWT中获取用户ID
        // 这里简化处理，实际项目中需要集成Spring Security
        return null;
    }

    /**
     * 获取当前用户名
     */
    private String getCurrentUsername() {
        // TODO: 从SecurityContext或JWT中获取用户名
        return null;
    }

    /**
     * 获取客户端IP地址
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 对于通过多个代理的情况，第一个IP为客户端真实IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    /**
     * 从URI中提取模块名
     */
    private String extractModule(String uri) {
        if (uri == null || uri.isEmpty()) {
            return "unknown";
        }

        // 例如：/api/purchase/order/list -> purchase
        String[] parts = uri.split("/");
        if (parts.length >= 3) {
            return parts[2]; // api后面的第一部分
        }
        return "other";
    }

    /**
     * 提取操作描述
     */
    private String extractOperation(ProceedingJoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().getName();

        // 根据方法名推断操作
        if (methodName.startsWith("save") || methodName.startsWith("create") || methodName.startsWith("add")) {
            return "新增";
        } else if (methodName.startsWith("update") || methodName.startsWith("modify")) {
            return "修改";
        } else if (methodName.startsWith("delete") || methodName.startsWith("remove")) {
            return "删除";
        } else if (methodName.startsWith("get") || methodName.startsWith("find") || methodName.startsWith("query")) {
            return "查询";
        } else if (methodName.startsWith("list") || methodName.startsWith("page")) {
            return "列表";
        }

        return methodName;
    }
}
