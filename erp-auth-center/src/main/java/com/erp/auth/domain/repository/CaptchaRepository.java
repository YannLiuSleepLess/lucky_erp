package com.erp.auth.domain.repository;

import java.util.Optional;

/**
 * 验证码仓储接口
 * 定义验证码的业务存储和查询能力
 *
 * @author ERP Team
 */
public interface CaptchaRepository {

    /**
     * 保存验证码
     *
     * @param captchaId     验证码ID
     * @param code          验证码文本
     * @param expireSeconds 过期时间（秒）
     */
    void saveCaptcha(String captchaId, String code, long expireSeconds);

    /**
     * 获取验证码
     *
     * @param captchaId 验证码ID
     * @return 验证码文本（不存在返回 Optional.empty()）
     */
    Optional<String> getCaptcha(String captchaId);

    /**
     * 删除验证码
     *
     * @param captchaId 验证码ID
     */
    void deleteCaptcha(String captchaId);

    /**
     * 检查 IP 是否被限流
     *
     * @param clientIp      客户端IP
     * @param maxCount      最大次数
     * @param windowSeconds 时间窗口（秒）
     * @return 是否被限流
     */
    boolean isRateLimited(String clientIp, int maxCount, long windowSeconds);

    /**
     * 增加 IP 访问计数
     *
     * @param clientIp      客户端IP
     * @param windowSeconds 时间窗口（秒）
     */
    void incrementRateLimit(String clientIp, long windowSeconds);
}
