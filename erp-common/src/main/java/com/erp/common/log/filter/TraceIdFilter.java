package com.erp.common.log.filter;

import com.erp.common.log.constant.LogConstant;
import com.erp.common.log.context.TraceIdContext;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;

/**
 * TraceId过滤器 - 负责生成和传递全链路追踪ID
 */
@Slf4j
public class TraceIdFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        try {
            // 从请求头中获取traceId，如果没有则生成新的
            String traceId = httpRequest.getHeader(LogConstant.HEADER_TRACE_ID);
            if (traceId == null || traceId.isEmpty()) {
                traceId = TraceIdContext.generateTraceId();
            }

            // 设置到MDC
            TraceIdContext.setTraceId(traceId);

            // 设置响应头，方便下游服务获取
            httpResponse.setHeader(LogConstant.HEADER_TRACE_ID, traceId);

            chain.doFilter(request, response);

        } finally {
            // 清理MDC，防止内存泄漏
            TraceIdContext.clear();
        }
    }
}
