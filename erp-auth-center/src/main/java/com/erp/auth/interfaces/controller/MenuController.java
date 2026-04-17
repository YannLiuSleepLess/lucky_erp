package com.erp.auth.interfaces.controller;

import com.erp.auth.application.dto.MenuDTO;
import com.erp.auth.application.service.MenuAppService;
import com.erp.common.result.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 菜单管理控制器
 * 提供菜单相关的RESTful API接口
 *
 * @author ERP Team
 */
@Tag(name = "菜单管理", description = "菜单的增删改查、树形结构查询等管理接口")
@RestController
@RequestMapping("/menu")
@RequiredArgsConstructor
public class MenuController {

    private final MenuAppService menuAppService;

    /**
     * 保存菜单信息
     *
     * @param dto 菜单数据传输对象
     * @return 保存后的菜单信息
     */
    @Operation(summary = "创建菜单", description = "新增菜单信息，包含菜单名称、路径、权限标识等")
    @PostMapping
    public R<MenuDTO> save(@RequestBody MenuDTO dto) {
        return R.ok(menuAppService.save(dto));
    }

    /**
     * 更新菜单信息
     *
     * @param dto 菜单数据传输对象
     * @return 更新后的菜单信息
     */
    @Operation(summary = "更新菜单", description = "修改菜单基本信息")
    @PutMapping
    public R<MenuDTO> update(@RequestBody MenuDTO dto) {
        return R.ok(menuAppService.save(dto));
    }

    /**
     * 根据ID删除菜单
     *
     * @param id 菜单ID
     * @return 操作结果
     */
    @Operation(summary = "删除菜单", description = "根据菜单ID逻辑删除菜单")
    @DeleteMapping("/{id}")
    public R<Void> deleteById(@Parameter(description = "菜单ID", required = true) @PathVariable Long id) {
        menuAppService.deleteById(id);
        return R.ok();
    }

    /**
     * 根据ID查询菜单信息
     *
     * @param id 菜单ID
     * @return 菜单信息
     */
    @Operation(summary = "查询菜单详情", description = "根据菜单ID查询菜单详细信息")
    @GetMapping("/{id}")
    public R<MenuDTO> findById(@Parameter(description = "菜单ID", required = true) @PathVariable Long id) {
        return R.ok(menuAppService.findById(id));
    }

    /**
     * 根据父菜单ID查询子菜单列表
     *
     * @param parentId 父菜单ID
     * @return 子菜单列表
     */
    @Operation(summary = "查询子菜单", description = "根据父菜单ID查询其下的所有子菜单列表")
    @GetMapping("/parent/{parentId}")
    public R<List<MenuDTO>> findByParentId(@Parameter(description = "父菜单ID，0表示查询根菜单", required = true) @PathVariable Long parentId) {
        return R.ok(menuAppService.findByParentId(parentId));
    }

    /**
     * 查询所有菜单列表
     *
     * @return 菜单列表
     */
    @Operation(summary = "查询所有菜单", description = "查询系统中的所有菜单列表（树形结构）")
    @GetMapping
    public R<List<MenuDTO>> findAll() {
        return R.ok(menuAppService.findAll());
    }

    /**
     * 根据租户ID查询菜单列表
     *
     * @param tenantId 租户ID
     * @return 菜单列表
     */
    @Operation(summary = "查询租户菜单", description = "根据租户ID查询该租户可用的所有菜单列表")
    @GetMapping("/tenant/{tenantId}")
    public R<List<MenuDTO>> findByTenantId(@Parameter(description = "租户ID", required = true) @PathVariable Long tenantId) {
        return R.ok(menuAppService.findByTenantId(tenantId));
    }
}