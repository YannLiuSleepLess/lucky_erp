package com.erp.common.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 定时任务配置
 * 启用 Spring 定时任务支持，用于领域事件 Outbox 处理器
 */
@Configuration
@EnableScheduling
public class SchedulingConfig {
}
