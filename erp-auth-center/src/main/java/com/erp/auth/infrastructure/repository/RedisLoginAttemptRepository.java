package com.erp.auth.infrastructure.repository;

import com.erp.auth.domain.repository.LoginAttemptRepository;
import com.erp.common.redis.RedisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

/**
 * 基于 Redis 的登录尝试仓储实现
 *
 * @author ERP Team
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class RedisLoginAttemptRepository implements LoginAttemptRepository {

    /**
     * 登录失败计数Key前缀
     */
    private static final String LOGIN_FAIL_KEY_PREFIX = "login:fail:";

    private final RedisService redisService;

    @Override
    public int getFailCount(String account) {
        String failKey = LOGIN_FAIL_KEY_PREFIX + account;
        return redisService.get(failKey)
                .map(countStr -> {
                    try {
                        return Integer.parseInt(countStr);
                    } catch (NumberFormatException e) {
                        log.warn("解析登录失败计数失败: account={}, value={}", account, countStr);
                        return 0;
                    }
                })
                .orElse(0);
    }

    @Override
    public void recordFail(String account, long lockSeconds) {
        String failKey = LOGIN_FAIL_KEY_PREFIX + account;

        // 如果键不存在，先初始化为 0 并设置过期时间
        if (!redisService.exists(failKey)) {
            redisService.set(failKey, "0", lockSeconds);
        }

        // 递增计数
        Long count = redisService.increment(failKey);
        log.info("记录登录失败，account: {}, count: {}", account, count);
    }

    @Override
    public void clearFailCount(String account) {
        String failKey = LOGIN_FAIL_KEY_PREFIX + account;
        redisService.delete(failKey);
        log.debug("清除登录失败计数，account: {}", account);
    }
}
