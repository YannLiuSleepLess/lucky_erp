package com.erp.auth.application.service;

import com.erp.auth.domain.dto.CaptchaResponseDTO;
import com.erp.auth.domain.repository.CaptchaRepository;
import com.erp.auth.exception.AuthErrorCodeEnum;
import com.erp.auth.infrastructure.util.CaptchaGenerator;
import com.erp.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * 验证码应用服务
 * 负责验证码的生成、存储和校验
 *
 * @author ERP Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CaptchaAppService {

    /**
     * 验证码有效期（秒）
     */
    private static final long CAPTCHA_EXPIRE_SECONDS = 300;
    /**
     * IP限流窗口（秒）
     */
    private static final long RATE_LIMIT_WINDOW_SECONDS = 60;
    /**
     * IP限流最大次数
     */
    private static final int RATE_LIMIT_MAX_COUNT = 5;

    private final CaptchaGenerator captchaGenerator;
    private final CaptchaRepository captchaRepository;

    /**
     * 生成验证码
     *
     * @param clientIp 客户端IP（用于防刷）
     * @return 验证码响应
     */
    public CaptchaResponseDTO generateCaptcha(String clientIp) {
        // 1. 检查IP限流
        checkRateLimit(clientIp);

        // 2. 生成验证码
        CaptchaGenerator.CaptchaData captchaData = captchaGenerator.generate();

        // 3. 生成唯一ID
        String captchaId = UUID.randomUUID().toString().replace("-", "");

        // 4. 存储到Redis（5分钟过期）
        captchaRepository.saveCaptcha(captchaId, captchaData.text(), CAPTCHA_EXPIRE_SECONDS);

        log.info("生成验证码成功，captchaId: {}, clientIp: {}", captchaId, clientIp);

        // 5. 返回响应（不包含验证码文本）
        return CaptchaResponseDTO.builder()
                .captchaId(captchaId)
                .image(captchaData.base64Image())
                .expireIn((int) CAPTCHA_EXPIRE_SECONDS)
                .build();
    }

    /**
     * 校验验证码
     *
     * @param captchaId   验证码ID
     * @param captchaCode 用户输入的验证码
     */
    public void validateCaptcha(String captchaId, String captchaCode) {
        if (captchaId == null || captchaId.isEmpty()) {
            throw new BusinessException(AuthErrorCodeEnum.CAPTCHA_INVALID);
        }

        if (captchaCode == null || captchaCode.isEmpty()) {
            throw new BusinessException(AuthErrorCodeEnum.CAPTCHA_INVALID);
        }

        // 从仓储获取验证码
        String storedCode = captchaRepository.getCaptcha(captchaId)
                .orElseThrow(() -> {
                    log.warn("验证码不存在或已过期，captchaId: {}", captchaId);
                    return new BusinessException(AuthErrorCodeEnum.CAPTCHA_INVALID);
                });

        // 不区分大小写比较
        if (!storedCode.equalsIgnoreCase(captchaCode)) {
            log.warn("验证码错误，captchaId: {}, input: {}, expected: {}", captchaId, captchaCode, storedCode);
            throw new BusinessException(AuthErrorCodeEnum.CAPTCHA_INVALID);
        }

        // 验证成功后立即删除（防止重放攻击）
        captchaRepository.deleteCaptcha(captchaId);
        log.debug("验证码校验成功，captchaId: {}", captchaId);
    }

    /**
     * 检查IP限流
     *
     * @param clientIp 客户端IP
     */
    private void checkRateLimit(String clientIp) {
        if (clientIp == null || clientIp.isEmpty()) {
            return;
        }

        // 检查是否被限流
        if (captchaRepository.isRateLimited(clientIp, RATE_LIMIT_MAX_COUNT, RATE_LIMIT_WINDOW_SECONDS)) {
            log.warn("IP限流触发，clientIp: {}", clientIp);
            throw new BusinessException(AuthErrorCodeEnum.CAPTCHA_TOO_FREQUENT);
        }

        // 增加访问计数
        captchaRepository.incrementRateLimit(clientIp, RATE_LIMIT_WINDOW_SECONDS);
    }
}
