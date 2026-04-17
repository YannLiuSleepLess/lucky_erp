package com.erp.auth.interfaces.controller;

import com.erp.auth.application.dto.TenantDTO;
import com.erp.auth.application.service.TenantAppService;
import com.erp.common.result.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 租户管理控制器
 * 提供租户的CRUD操作和状态管理接口
 */
@Tag(name = "租户管理", description = "租户的增删改查、启用禁用等管理接口")
@RestController
@RequestMapping("/tenant")
@RequiredArgsConstructor
public class TenantController {

    private final TenantAppService tenantAppService;

    /**
     * 保存租户
     *
     * @param dto 租户DTO
     * @return 保存后的租户DTO
     */
    @Operation(summary = "创建租户", description = "新增租户信息，包含租户名称、代码等")
    @PostMapping
    public R<TenantDTO> save(@RequestBody TenantDTO dto) {
        TenantDTO result = tenantAppService.save(dto);
        return R.ok(result);
    }

    /**
     * 更新租户信息
     *
     * @param dto 租户DTO
     * @return 更新后的租户DTO
     */
    @Operation(summary = "更新租户", description = "修改租户基本信息")
    @PutMapping
    public R<TenantDTO> update(@RequestBody TenantDTO dto) {
        TenantDTO result = tenantAppService.save(dto);
        return R.ok(result);
    }

    /**
     * 根据ID删除租户
     *
     * @param id 租户ID
     * @return 操作结果
     */
    @Operation(summary = "删除租户", description = "根据租户ID逻辑删除租户")
    @DeleteMapping("/{id}")
    public R<Void> deleteById(@Parameter(description = "租户ID", required = true) @PathVariable Long id) {
        tenantAppService.deleteById(id);
        return R.ok();
    }

    /**
     * 根据ID查找租户
     *
     * @param id 租户ID
     * @return 租户DTO
     */
    @Operation(summary = "查询租户详情", description = "根据租户ID查询租户详细信息")
    @GetMapping("/{id}")
    public R<TenantDTO> findById(@Parameter(description = "租户ID", required = true) @PathVariable Long id) {
        TenantDTO result = tenantAppService.findById(id);
        return R.ok(result);
    }

    /**
     * 根据代码查找租户
     *
     * @param code 租户代码
     * @return 租户DTO
     */
    @Operation(summary = "根据代码查询租户", description = "根据租户代码查询租户详细信息（用于登录页面）")
    @GetMapping("/code/{code}")
    public R<TenantDTO> findByCode(@Parameter(description = "租户代码", required = true) @PathVariable String code) {
        TenantDTO result = tenantAppService.findByCode(code);
        return R.ok(result);
    }

    /**
     * 根据自定义ID查找租户
     *
     * @param customId 租户自定义ID
     * @return 租户DTO
     */
    @Operation(summary = "根据自定义ID查询租户", description = "根据租户自定义ID查询租户详细信息（用于APISIX网关转换）")
    @GetMapping("/custom-id/{customId}")
    public R<TenantDTO> findByCustomId(@Parameter(description = "租户自定义ID", required = true) @PathVariable String customId) {
        TenantDTO result = tenantAppService.findByCustomId(customId);
        return R.ok(result);
    }

    /**
     * 根据状态查找租户
     *
     * @param status 租户状态
     * @return 租户DTO列表
     */
    @Operation(summary = "根据状态查询租户", description = "根据租户状态（0-禁用，1-启用）查询租户列表")
    @GetMapping("/status/{status}")
    public R<List<TenantDTO>> findByStatus(@Parameter(description = "租户状态：0-禁用，1-启用", required = true) @PathVariable Integer status) {
        List<TenantDTO> result = tenantAppService.findByStatus(status);
        return R.ok(result);
    }

    /**
     * 查找所有租户
     *
     * @return 租户DTO列表
     */
    @Operation(summary = "查询所有租户", description = "查询系统中的所有租户列表（用于登录页面选择租户）")
    @GetMapping
    public R<List<TenantDTO>> findAll() {
        List<TenantDTO> result = tenantAppService.findAll();
        return R.ok(result);
    }

    /**
     * 设置当前租户
     *
     * @param tenantId 租户ID
     * @return 操作结果
     */
    @Operation(summary = "设置当前租户", description = "设置当前会话的租户上下文")
    @PostMapping("/current/{tenantId}")
    public R<Void> setCurrentTenant(@Parameter(description = "租户ID", required = true) @PathVariable Long tenantId) {
        tenantAppService.setCurrentTenant(tenantId);
        return R.ok();
    }

    /**
     * 获取当前租户
     *
     * @return 当前租户ID
     */
    @Operation(summary = "获取当前租户", description = "获取当前会话的租户ID")
    @GetMapping("/current")
    public R<Long> getCurrentTenant() {
        Long tenantId = tenantAppService.getCurrentTenant();
        return R.ok(tenantId);
    }

    /**
     * 清除当前租户
     *
     * @return 操作结果
     */
    @Operation(summary = "清除当前租户", description = "清除当前会话的租户上下文")
    @PostMapping("/clear")
    public R<Void> clearCurrentTenant() {
        tenantAppService.clearCurrentTenant();
        return R.ok();
    }

    /**
     * 启用租户
     *
     * @param id 租户ID
     * @return 操作结果
     */
    @Operation(summary = "启用租户", description = "将指定租户状态设置为启用")
    @PostMapping("/enable/{id}")
    public R<Void> enableTenant(@Parameter(description = "租户ID", required = true) @PathVariable Long id) {
        tenantAppService.enableTenant(id);
        return R.ok();
    }

    /**
     * 禁用租户
     *
     * @param id 租户ID
     * @return 操作结果
     */
    @Operation(summary = "禁用租户", description = "将指定租户状态设置为禁用")
    @PostMapping("/disable/{id}")
    public R<Void> disableTenant(@Parameter(description = "租户ID", required = true) @PathVariable Long id) {
        tenantAppService.disableTenant(id);
        return R.ok();
    }
}
