package com.erp.common.exception;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 异常处理自动配置类
 * 自动注册全局异常处理器Bean
 *
 * @author ERP Team
 */
@Configuration
public class ExceptionAutoConfiguration {

    /**
     * 注册全局异常处理器
     *
     * @return 全局异常处理器实例
     */
    @Bean
    public GlobalExceptionHandler globalExceptionHandler() {
        return new GlobalExceptionHandler();
    }
}
