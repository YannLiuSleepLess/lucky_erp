package com.erp.common.redis;

import org.redisson.api.RLock;
import org.redisson.api.RRateLimiter;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Redis 统一服务接口
 * 提供通用的 Redis 操作能力，封装在 erp-common 模块中供所有服务使用
 *
 * @author ERP Team
 */
public interface RedisService {

    // ==================== 基础 KV 操作 ====================

    /**
     * 设置字符串值
     *
     * @param key           键
     * @param value         值
     * @param expireSeconds 过期时间（秒）
     */
    void set(String key, String value, long expireSeconds);

    /**
     * 获取字符串值
     *
     * @param key 键
     * @return 值（不存在返回 Optional.empty()）
     */
    Optional<String> get(String key);

    /**
     * 删除键
     *
     * @param key 键
     * @return 是否删除成功
     */
    boolean delete(String key);

    /**
     * 判断键是否存在
     *
     * @param key 键
     * @return 是否存在
     */
    boolean exists(String key);

    /**
     * 设置键的过期时间
     *
     * @param key           键
     * @param expireSeconds 过期时间（秒）
     */
    void expire(String key, long expireSeconds);

    // ==================== 数值操作 ====================

    /**
     * 递增（原子操作）
     *
     * @param key   键
     * @param delta 增量
     * @return 递增后的值
     */
    Long increment(String key, long delta);

    /**
     * 递增 1（原子操作）
     *
     * @param key 键
     * @return 递增后的值
     */
    Long increment(String key);

    // ==================== 分布式锁 ====================

    /**
     * 获取分布式锁
     *
     * @param lockKey 锁的键
     * @return RLock 对象
     */
    RLock getLock(String lockKey);

    /**
     * 尝试获取锁
     *
     * @param lockKey   锁的键
     * @param waitTime  等待时间（秒）
     * @param leaseTime 锁持有时间（秒）
     * @return 是否获取成功
     */
    boolean tryLock(String lockKey, long waitTime, long leaseTime);

    /**
     * 释放锁
     *
     * @param lockKey 锁的键
     */
    void unlock(String lockKey);

    // ==================== 限流器 ====================

    /**
     * 获取限流器
     *
     * @param rateLimiterKey 限流器的键
     * @return RRateLimiter 对象
     */
    RRateLimiter getRateLimiter(String rateLimiterKey);

    /**
     * 尝试获取许可（用于限流）
     *
     * @param rateLimiterKey 限流器的键
     * @param permits        许可数量
     * @return 是否获取成功
     */
    boolean tryAcquire(String rateLimiterKey, int permits);

    // ==================== Hash 操作 ====================

    /**
     * 设置 Hash 字段
     *
     * @param key     键
     * @param hashKey Hash 字段
     * @param value   值
     */
    void hSet(String key, String hashKey, String value);

    /**
     * 获取 Hash 字段值
     *
     * @param key     键
     * @param hashKey Hash 字段
     * @return 值（不存在返回 Optional.empty()）
     */
    Optional<String> hGet(String key, String hashKey);

    /**
     * 删除 Hash 字段
     *
     * @param key      键
     * @param hashKeys Hash 字段列表
     * @return 删除的数量
     */
    Long hDelete(String key, String... hashKeys);

    /**
     * 批量设置 Hash 字段（使用 Pipeline 优化）
     *
     * @param key  键
     * @param hash Hash 字段映射
     */
    void hSetAll(String key, java.util.Map<String, String> hash);

    /**
     * 批量获取 Hash 字段值
     *
     * @param key      键
     * @param hashKeys Hash 字段列表
     * @return Hash 字段映射（只返回存在的字段）
     */
    Map<String, String> hGetAll(String key, List<String> hashKeys);

    /**
     * 设置 Hash 的过期时间
     *
     * @param key           键
     * @param expireSeconds 过期时间（秒）
     */
    void hExpire(String key, long expireSeconds);

    // ==================== 批量操作 ====================

    /**
     * 批量删除键（通过模式匹配）
     *
     * @param pattern 键模式（支持通配符）
     * @return 删除的数量
     */
    Long deleteByPattern(String pattern);
}
