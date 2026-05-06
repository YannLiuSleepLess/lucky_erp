package com.erp.auth.infrastructure.repository;

import com.erp.auth.domain.repository.CaptchaRepository;
import com.erp.common.redis.RedisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 基于 Redis 的验证码仓储实现
 * 将通用的 Redis 能力适配为验证码业务领域的仓储接口
 *
 * @author ERP Team
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class RedisCaptchaRepository implements CaptchaRepository {

    /**
     * Redis Key 前缀
     */
    private static final String CAPTCHA_KEY_PREFIX = "captcha:";
    /**
     * IP 限流 Key 前缀
     */
    private static final String RATE_LIMIT_KEY_PREFIX = "captcha:rate:";

    private final RedisService redisService;

    @Override
    public void saveCaptcha(String captchaId, String code, long expireSeconds) {
        String redisKey = CAPTCHA_KEY_PREFIX + captchaId;
        redisService.set(redisKey, code, expireSeconds);
        log.debug("保存验证码到Redis: captchaId={}", captchaId);
    }

    @Override
    public Optional<String> getCaptcha(String captchaId) {
        String redisKey = CAPTCHA_KEY_PREFIX + captchaId;
        return redisService.get(redisKey);
    }

    @Override
    public void deleteCaptcha(String captchaId) {
        String redisKey = CAPTCHA_KEY_PREFIX + captchaId;
        redisService.delete(redisKey);
        log.debug("从Redis删除验证码: captchaId={}", captchaId);
    }

    @Override
    public boolean isRateLimited(String clientIp, int maxCount, long windowSeconds) {
        String rateLimitKey = RATE_LIMIT_KEY_PREFIX + clientIp;

        // 获取当前计数
        Optional<String> countStr = redisService.get(rateLimitKey);

        if (countStr.isPresent()) {
            try {
                int count = Integer.parseInt(countStr.get());
                return count >= maxCount;
            } catch (NumberFormatException e) {
                log.warn("解析限流计数失败: key={}, value={}", rateLimitKey, countStr.get());
                return false;
            }
        }

        return false;
    }

    @Override
    public void incrementRateLimit(String clientIp, long windowSeconds) {
        String rateLimitKey = RATE_LIMIT_KEY_PREFIX + clientIp;

        // 使用原子递增操作，如果键不存在会自动创建并初始化为 0
        Long count = redisService.increment(rateLimitKey);

        // 如果是第一次访问（count == 1），设置过期时间
        if (count != null && count == 1) {
            redisService.expire(rateLimitKey, windowSeconds);
        }

        log.debug("增加IP访问计数: clientIp={}, count={}", clientIp, count);
    }
}
