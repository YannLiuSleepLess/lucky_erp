package com.erp.common.log.aspect;

import com.erp.common.log.context.TraceIdContext;
import com.erp.common.log.util.LogUtil;
import com.erp.common.result.R;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.*;

/**
 * Controller层日志切面
 * 拦截所有Controller接口，自动打印请求和响应信息
 */
@Slf4j
@Aspect
public class ControllerLogAspect {

    /**
     * 定义切点 - 拦截所有Controller方法
     */
    @Pointcut("@within(org.springframework.web.bind.annotation.RestController) || " +
            "@within(org.springframework.stereotype.Controller)")
    public void controllerPointcut() {
    }

    /**
     * 环绕通知
     */
    @Around("controllerPointcut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return joinPoint.proceed();
        }

        HttpServletRequest request = attributes.getRequest();
        String requestURI = request.getRequestURI();
        String requestMethod = request.getMethod();
        String clientIp = getClientIp(request);

        // 构建请求参数
        Object[] args = joinPoint.getArgs();
        String params = buildRequestParams(args);

        // 记录请求头
        Map<String, String> headers = buildRequestHeaders(request);

        long startTime = System.currentTimeMillis();

        log.info("[请求开始] URI={}, Method={}, IP={}, TraceId={}, Headers={}, Params={}",
                requestURI, requestMethod, clientIp, TraceIdContext.getTraceId(),
                LogUtil.toJson(headers), params);

        Object result;
        try {
            result = joinPoint.proceed();

            long costTime = System.currentTimeMillis() - startTime;

            // 如果返回的是R类型，设置traceId
            if (result instanceof R) {
                R<?> r = (R<?>) result;
                // 使用反射设置traceId
                setTraceIdToR(r);
            }

            log.info("[请求完成] URI={}, Method={}, Cost={}ms, Result={}",
                    requestURI, requestMethod, costTime, LogUtil.toJson(result));

            return result;

        } catch (Throwable e) {
            long costTime = System.currentTimeMillis() - startTime;
            log.error("[请求异常] URI={}, Method={}, Cost={}ms, Error={}",
                    requestURI, requestMethod, costTime, e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 获取客户端IP
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 多个代理情况，取第一个IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    /**
     * 构建请求参数
     */
    private String buildRequestParams(Object[] args) {
        if (args == null || args.length == 0) {
            return "[]";
        }

        // 过滤掉HttpServletRequest和HttpServletResponse对象
        List<Object> filteredArgs = new ArrayList<>();
        for (Object arg : args) {
            if (arg != null &&
                    !(arg instanceof jakarta.servlet.http.HttpServletRequest) &&
                    !(arg instanceof jakarta.servlet.http.HttpServletResponse)) {
                filteredArgs.add(arg);
            }
        }

        return LogUtil.toJson(filteredArgs);
    }

    /**
     * 构建请求头
     */
    private Map<String, String> buildRequestHeaders(HttpServletRequest request) {
        Map<String, String> headers = new HashMap<>();
        Enumeration<String> headerNames = request.getHeaderNames();
        while (headerNames.hasMoreElements()) {
            String headerName = headerNames.nextElement();
            // 只记录关键请求头
            if (isImportantHeader(headerName)) {
                headers.put(headerName, request.getHeader(headerName));
            }
        }
        return headers;
    }

    /**
     * 判断是否重要请求头
     */
    private boolean isImportantHeader(String headerName) {
        String lowerName = headerName.toLowerCase();
        return lowerName.contains("content-type") ||
                lowerName.contains("authorization") ||
                lowerName.contains("user-agent") ||
                lowerName.contains("x-requested-with") ||
                lowerName.contains("x-trace-id");
    }

    /**
     * 设置traceId到R对象
     */
    private void setTraceIdToR(R<?> r) {
        try {
            java.lang.reflect.Field traceIdField = R.class.getDeclaredField("requestId");
            traceIdField.setAccessible(true);
            traceIdField.set(r, TraceIdContext.getTraceId());
        } catch (NoSuchFieldException | IllegalAccessException e) {
            log.warn("设置traceId到R对象失败: {}", e.getMessage());
        }
    }
}
