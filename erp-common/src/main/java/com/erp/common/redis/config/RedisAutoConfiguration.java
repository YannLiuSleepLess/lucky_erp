package com.erp.common.redis.config;

import com.erp.common.redis.RedisService;
import com.erp.common.redis.impl.RedissonRedisService;
import org.redisson.api.RedissonClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Redis 自动配置类
 * 当检测到 RedissonClient 存在时，自动注册 RedisService Bean
 *
 * @author ERP Team
 */
@Configuration
@ConditionalOnClass(RedissonClient.class)
public class RedisAutoConfiguration {

    /**
     * 注册 RedisService Bean
     * 如果用户没有自定义 RedisService，则使用默认实现
     */
    @Bean
    @ConditionalOnMissingBean(RedisService.class)
    public RedisService redisService(RedissonClient redissonClient) {
        return new RedissonRedisService(redissonClient);
    }
}
