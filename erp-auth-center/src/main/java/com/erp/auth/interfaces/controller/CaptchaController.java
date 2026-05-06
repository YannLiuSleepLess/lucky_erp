package com.erp.auth.interfaces.controller;

import com.erp.auth.application.service.CaptchaAppService;
import com.erp.auth.domain.dto.CaptchaResponseDTO;
import com.erp.common.result.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 验证码控制器
 * 提供验证码生成接口
 *
 * @author ERP Team
 */
@Tag(name = "验证码管理", description = "登录验证码生成接口")
@RestController
@RequestMapping("/captcha")
@RequiredArgsConstructor
public class CaptchaController {

    private final CaptchaAppService captchaAppService;

    /**
     * 获取图形验证码
     *
     * @param request HTTP请求（用于获取客户端IP）
     * @return 验证码ID和Base64图片
     */
    @Operation(summary = "获取验证码", description = "生成图形验证码，返回验证码ID和Base64编码的图片")
    @GetMapping
    public R<CaptchaResponseDTO> getCaptcha(HttpServletRequest request) {
        // 获取客户端IP
        String clientIp = getClientIp(request);

        // 生成验证码
        CaptchaResponseDTO response = captchaAppService.generateCaptcha(clientIp);

        return R.ok(response);
    }

    /**
     * 获取客户端IP地址
     *
     * @param request HTTP请求
     * @return 客户端IP
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 多个代理时，第一个IP为真实IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
