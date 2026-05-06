package com.erp.auth.interfaces.controller;

import com.erp.auth.application.service.RoleAppService;
import com.erp.auth.domain.dto.RoleDTO;
import com.erp.auth.domain.dto.req.RolePageQueryReqDTO;
import com.erp.common.result.PageResult;
import com.erp.common.result.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 角色管理控制器
 * 提供角色相关的RESTful API接口
 *
 * @author ERP Team
 */
@Tag(name = "角色管理", description = "角色的增删改查、权限分配等管理接口")
@RestController
@RequestMapping("/role")
@RequiredArgsConstructor
public class RoleController {

    private final RoleAppService roleAppService;

    /**
     * 保存角色信息
     *
     * @param dto 角色数据传输对象
     * @return 保存后的角色信息
     */
    @Operation(summary = "创建角色", description = "新增角色信息，包含角色名称、编码等")
    @PostMapping
    public R<RoleDTO> save(@RequestBody RoleDTO dto) {
        return R.ok(roleAppService.save(dto));
    }

    /**
     * 更新角色信息
     *
     * @param dto 角色数据传输对象
     * @return 更新后的角色信息
     */
    @Operation(summary = "更新角色", description = "修改角色基本信息")
    @PutMapping
    public R<RoleDTO> update(@RequestBody RoleDTO dto) {
        return R.ok(roleAppService.save(dto));
    }

    /**
     * 根据ID删除角色
     *
     * @param id 角色ID
     * @return 操作结果
     */
    @Operation(summary = "删除角色", description = "根据角色ID逻辑删除角色")
    @DeleteMapping("/{id}")
    public R<Void> deleteById(@Parameter(description = "角色ID", required = true) @PathVariable Long id) {
        roleAppService.deleteById(id);
        return R.ok();
    }

    /**
     * 根据ID查询角色信息
     *
     * @param id 角色ID
     * @return 角色信息
     */
    @Operation(summary = "查询角色详情", description = "根据角色ID查询角色详细信息")
    @GetMapping("/{id}")
    public R<RoleDTO> findById(@Parameter(description = "角色ID", required = true) @PathVariable Long id) {
        return R.ok(roleAppService.findById(id));
    }

    /**
     * 查询所有角色列表
     *
     * @return 角色列表
     */
    @Operation(summary = "查询所有角色", description = "查询系统中的所有角色列表")
    @GetMapping
    public R<List<RoleDTO>> findAll() {
        return R.ok(roleAppService.findAll());
    }

    /**
     * 根据菜单ID查询角色列表
     *
     * @param menuId 菜单ID
     * @return 角色列表
     */
    @Operation(summary = "查询拥有菜单权限的角色", description = "根据菜单ID查询拥有该菜单权限的所有角色")
    @GetMapping("/menu/{menuId}")
    public R<List<RoleDTO>> findByMenuId(@Parameter(description = "菜单ID", required = true) @PathVariable Long menuId) {
        return R.ok(roleAppService.findByMenuId(menuId));
    }

    /**
     * 为角色分配菜单权限
     *
     * @param roleId  角色ID
     * @param menuIds 菜单ID列表
     * @return 操作结果
     */
    @Operation(summary = "为角色分配菜单权限", description = "为指定角色批量分配菜单权限")
    @PostMapping("/assign-menus")
    public R<Void> assignMenus(
            @Parameter(description = "角色ID", required = true) @RequestParam("roleId") Long roleId,
            @RequestBody List<Long> menuIds) {
        roleAppService.assignMenus(roleId, menuIds);
        return R.ok();
    }

    /**
     * 为角色分配用户
     *
     * @param roleId  角色ID
     * @param userIds 用户ID列表
     * @return 操作结果
     */
    @Operation(summary = "为角色分配用户", description = "为指定角色批量关联用户")
    @PostMapping("/assign-users")
    public R<Void> assignUsers(
            @Parameter(description = "角色ID", required = true) @RequestParam("roleId") Long roleId,
            @RequestBody List<Long> userIds) {
        roleAppService.assignUsers(roleId, userIds);
        return R.ok();
    }

    /**
     * 分页查询角色
     * 支持多条件组合查询（角色名称、角色编码、状态）
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 角色分页结果
     */
    @Operation(summary = "分页查询角色", description = "支持多条件组合查询（角色名称、角色编码、状态）")
    @PostMapping("/page")
    public R<PageResult<RoleDTO>> pageQuery(@Valid @RequestBody RolePageQueryReqDTO queryReqDTO) {
        return R.ok(roleAppService.pageQuery(queryReqDTO));
    }

    /**
     * 根据关键词模糊查询角色
     * 关键词为空时返回最新20条角色，传关键词时在角色名称和角色编码中模糊匹配（最多20条）
     *
     * @param keyword 搜索关键词
     * @return 角色列表
     */
    @Operation(summary = "关键词搜索角色", description = "关键词为空时返回最新20条角色，传关键词时在角色名称和角色编码中模糊匹配（最多20条）")
    @GetMapping("/search")
    public R<List<RoleDTO>> searchByKeyword(@Parameter(description = "搜索关键词") @RequestParam(value = "keyword", required = false) String keyword) {
        List<RoleDTO> list = roleAppService.findByKeyword(keyword);
        return R.ok(list);
    }
}