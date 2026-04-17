package com.erp.common.tenant;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.stereotype.Component;

/**
 * Feign租户拦截器
 * 在微服务间调用时自动传递租户ID（Long型主键）
 * <p>
 * 主要功能：
 * - 从租户上下文中获取租户ID
 * - 将租户ID添加到Feign请求头中
 * - 确保跨服务调用时的租户隔离
 *
 * @author ERP Team
 */
@Component
public class TenantFeignInterceptor implements RequestInterceptor {

    private static final String TENANT_ID_HEADER = "X-Tenant-Id";

    /**
     * 应用租户ID到Feign请求
     * 在每次Feign调用前自动执行
     *
     * @param template Feign请求模板
     */
    @Override
    public void apply(RequestTemplate template) {
        Long tenantId = TenantContextHolder.getTenantId();
        if (tenantId != null) {
            template.header(TENANT_ID_HEADER, String.valueOf(tenantId));
        }
    }
}
