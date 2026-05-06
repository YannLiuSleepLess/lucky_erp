package com.erp.common.redis.impl;

import com.erp.common.redis.RedisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * Redisson 实现的 Redis 服务
 *
 * @author ERP Team
 */
@Slf4j
@RequiredArgsConstructor
public class RedissonRedisService implements RedisService {

    private final RedissonClient redissonClient;

    @Override
    public void set(String key, String value, long expireSeconds) {
        RBucket<String> bucket = redissonClient.getBucket(key);
        bucket.set(value, expireSeconds, TimeUnit.SECONDS);
        log.debug("Redis SET: key={}, expire={}s", key, expireSeconds);
    }

    @Override
    public Optional<String> get(String key) {
        RBucket<String> bucket = redissonClient.getBucket(key);
        String value = bucket.get();
        return Optional.ofNullable(value);
    }

    @Override
    public boolean delete(String key) {
        return redissonClient.getBucket(key).delete();
    }

    @Override
    public boolean exists(String key) {
        return redissonClient.getBucket(key).isExists();
    }

    @Override
    public void expire(String key, long expireSeconds) {
        redissonClient.getBucket(key).expire(expireSeconds, TimeUnit.SECONDS);
    }

    @Override
    public Long increment(String key, long delta) {
        try {
            return redissonClient.getAtomicLong(key).addAndGet(delta);
        } catch (Exception e) {
            // 如果键的值不是整数类型，删除后重新初始化
            log.warn("Redis increment 失败，尝试重置键值: key={}, error={}", key, e.getMessage());
            redissonClient.getBucket(key).delete();
            RAtomicLong atomicLong = redissonClient.getAtomicLong(key);
            atomicLong.set(0);
            return atomicLong.addAndGet(delta);
        }
    }

    @Override
    public Long increment(String key) {
        return increment(key, 1);
    }

    @Override
    public RLock getLock(String lockKey) {
        return redissonClient.getLock(lockKey);
    }

    @Override
    public boolean tryLock(String lockKey, long waitTime, long leaseTime) {
        RLock lock = redissonClient.getLock(lockKey);
        try {
            return lock.tryLock(waitTime, leaseTime, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("获取分布式锁被中断: lockKey={}", lockKey);
            return false;
        }
    }

    @Override
    public void unlock(String lockKey) {
        RLock lock = redissonClient.getLock(lockKey);
        if (lock.isHeldByCurrentThread()) {
            lock.unlock();
            log.debug("释放分布式锁: lockKey={}", lockKey);
        }
    }

    @Override
    public RRateLimiter getRateLimiter(String rateLimiterKey) {
        return redissonClient.getRateLimiter(rateLimiterKey);
    }

    @Override
    public boolean tryAcquire(String rateLimiterKey, int permits) {
        RRateLimiter rateLimiter = redissonClient.getRateLimiter(rateLimiterKey);
        // 如果限流器未初始化，先初始化（默认：每秒最多 100 次）
        if (!rateLimiter.isExists()) {
            rateLimiter.trySetRate(RateType.OVERALL, 100, 1, RateIntervalUnit.SECONDS);
        }
        return rateLimiter.tryAcquire(permits);
    }

    @Override
    public void hSet(String key, String hashKey, String value) {
        RMap<String, String> map = redissonClient.getMap(key);
        map.put(hashKey, value);
    }

    @Override
    public Optional<String> hGet(String key, String hashKey) {
        RMap<String, String> map = redissonClient.getMap(key);
        String value = map.get(hashKey);
        return Optional.ofNullable(value);
    }

    @Override
    public Long hDelete(String key, String... hashKeys) {
        RMap<String, String> map = redissonClient.getMap(key);
        long count = 0;
        for (String hashKey : hashKeys) {
            if (map.remove(hashKey) != null) {
                count++;
            }
        }
        return count;
    }

    @Override
    public void hSetAll(String key, Map<String, String> hash) {
        if (hash == null || hash.isEmpty()) {
            return;
        }

        // 使用 Pipeline 批量写入
        RBatch batch = redissonClient.createBatch();
        RMapAsync<String, String> mapAsync = batch.getMap(key);

        for (Map.Entry<String, String> entry : hash.entrySet()) {
            mapAsync.fastPutAsync(entry.getKey(), entry.getValue());
        }

        batch.execute();
        log.debug("Redis HSETALL: key={}, fieldCount={}", key, hash.size());
    }

    @Override
    public Map<String, String> hGetAll(String key, List<String> hashKeys) {
        if (hashKeys == null || hashKeys.isEmpty()) {
            return new HashMap<>();
        }

        RMap<String, String> map = redissonClient.getMap(key);
        Map<String, String> result = new HashMap<>();

        for (String hashKey : hashKeys) {
            String value = map.get(hashKey);
            if (value != null) {
                result.put(hashKey, value);
            }
        }

        log.debug("Redis HGETALL: key={}, requested={}, found={}", key, hashKeys.size(), result.size());
        return result;
    }

    @Override
    public void hExpire(String key, long expireSeconds) {
        redissonClient.getMap(key).expire(expireSeconds, TimeUnit.SECONDS);
        log.debug("Redis HEXPIRE: key={}, expire={}s", key, expireSeconds);
    }

    @Override
    public Long deleteByPattern(String pattern) {
        return redissonClient.getKeys().deleteByPattern(pattern);
    }
}
