package com.erp.auth.interfaces.controller;

import com.erp.auth.application.dto.LoginDTO;
import com.erp.auth.application.service.LoginAppService;
import com.erp.auth.application.service.TokenRefreshAppService;
import com.erp.common.result.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 登录认证控制器
 * 提供用户登录认证、Token刷新等RESTful API接口
 *
 * @author ERP Team
 */
@Tag(name = "登录认证", description = "用户登录、Token刷新等认证相关接口")
@RestController
@RequestMapping("/")
@RequiredArgsConstructor
public class LoginController {

    private final LoginAppService loginAppService;
    private final TokenRefreshAppService tokenRefreshAppService;

    /**
     * 用户登录
     *
     * @param dto 登录信息，包含账号和密码
     * @return 登录结果，包含Access Token、Refresh Token和用户信息
     */
    @Operation(summary = "用户登录", description = "使用账号密码登录系统，返回JWT Token对（Access Token + Refresh Token）")
    @PostMapping("/login")
    public R<Map<String, Object>> login(@RequestBody LoginDTO dto) {
        Map<String, Object> result = loginAppService.login(dto);
        if (result == null) {
            return R.failed(401, "账号或密码错误");
        }
        return R.ok(result);
    }

    /**
     * 刷新Token
     * 使用Refresh Token获取新的Access Token和Refresh Token
     *
     * @param request 包含refreshToken的请求体
     * @return 新的Token对
     */
    @Operation(summary = "刷新Token", description = "使用Refresh Token获取新的Access Token和Refresh Token对")
    @PostMapping("/refresh-token")
    public R<Map<String, Object>> refreshToken(@RequestBody Map<String, String> request) {
        String refreshToken = request.get("refreshToken");
        if (refreshToken == null || refreshToken.isEmpty()) {
            return R.failed(400, "缺少refreshToken参数");
        }

        Map<String, Object> result = tokenRefreshAppService.refreshToken(refreshToken);
        if (result == null) {
            return R.failed(401, "Refresh Token无效或已过期");
        }
        return R.ok(result);
    }
}