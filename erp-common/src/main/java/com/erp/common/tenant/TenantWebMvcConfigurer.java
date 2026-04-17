package com.erp.common.tenant;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC配置类
 * 注册租户拦截器到Spring MVC拦截器链
 *
 * @author ERP Team
 */
@Configuration
@RequiredArgsConstructor
public class TenantWebMvcConfigurer implements WebMvcConfigurer {

    private final TenantInterceptor tenantInterceptor;

    /**
     * 添加拦截器
     * 将租户拦截器注册到所有请求路径
     *
     * @param registry 拦截器注册器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(tenantInterceptor)
                .addPathPatterns("/**");
    }
}
