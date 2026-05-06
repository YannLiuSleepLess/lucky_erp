package com.erp.auth.infrastructure.util;

import com.wf.captcha.SpecCaptcha;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 验证码生成器（基于EasyCaptcha）
 *
 * @author ERP Team
 */
@Slf4j
@Component
public class CaptchaGenerator {

    /**
     * 验证码宽度
     */
    private static final int WIDTH = 130;

    /**
     * 验证码高度
     */
    private static final int HEIGHT = 48;

    /**
     * 验证码字符数
     */
    private static final int CHAR_COUNT = 4;

    /**
     * 生成验证码
     *
     * @return 验证码对象，包含文本和图片Base64
     */
    public CaptchaData generate() {
        SpecCaptcha captcha = new SpecCaptcha(WIDTH, HEIGHT, CHAR_COUNT);

        // 获取验证码文本
        String text = captcha.text();

        // 转换为Base64
        String base64Image = captcha.toBase64();

        log.debug("生成验证码，文本: {}", text);

        return new CaptchaData(text, base64Image);
    }

    /**
     * 验证码数据内部类
     */
    public record CaptchaData(String text, String base64Image) {
    }
}
