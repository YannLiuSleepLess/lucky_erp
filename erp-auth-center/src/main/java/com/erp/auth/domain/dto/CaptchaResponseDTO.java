package com.erp.auth.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 验证码响应DTO
 *
 * @author ERP Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CaptchaResponseDTO {
    /**
     * 验证码ID（用于登录时校验）
     */
    private String captchaId;

    /**
     * Base64编码的图片数据
     */
    private String image;

    /**
     * 验证码有效期（秒）
     */
    private Integer expireIn;
}
