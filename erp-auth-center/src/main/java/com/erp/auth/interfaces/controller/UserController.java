package com.erp.auth.interfaces.controller;

import com.erp.auth.application.dto.UserDTO;
import com.erp.auth.application.dto.req.UserPageQueryReqDTO;
import com.erp.auth.application.service.UserAppService;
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
 * 用户管理控制器
 * 提供用户相关的RESTful API接口
 *
 * @author ERP Team
 */
@Tag(name = "用户管理", description = "用户的增删改查、分页查询等管理接口")
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserAppService userAppService;

    /**
     * 保存用户信息
     *
     * @param dto 用户数据传输对象
     * @return 保存后的用户信息
     */
    @Operation(summary = "创建用户", description = "新增用户信息，包含账号、姓名、手机号等基本信息")
    @PostMapping
    public R<UserDTO> save(@RequestBody UserDTO dto) {
        return R.ok(userAppService.save(dto));
    }

    /**
     * 更新用户信息
     *
     * @param dto 用户数据传输对象
     * @return 更新后的用户信息
     */
    @Operation(summary = "更新用户", description = "修改用户基本信息")
    @PutMapping
    public R<UserDTO> update(@RequestBody UserDTO dto) {
        return R.ok(userAppService.save(dto));
    }

    /**
     * 根据ID删除用户
     *
     * @param id 用户ID
     * @return 操作结果
     */
    @Operation(summary = "删除用户", description = "根据用户ID逻辑删除用户")
    @DeleteMapping("/{id}")
    public R<Void> deleteById(@Parameter(description = "用户ID", required = true) @PathVariable Long id) {
        userAppService.deleteById(id);
        return R.ok();
    }

    /**
     * 重置用户密码
     * 将指定用户的密码重置为配置的默认密码
     *
     * @param id 用户ID
     * @return 操作结果
     */
    @Operation(summary = "重置用户密码", description = "将指定用户的密码重置为配置的默认密码")
    @PostMapping("/reset-password/{id}")
    public R<Void> resetPassword(@Parameter(description = "用户ID", required = true) @PathVariable Long id) {
        userAppService.resetPassword(id);
        return R.ok();
    }

    /**
     * 根据ID查询用户信息
     *
     * @param id 用户ID
     * @return 用户信息
     */
    @Operation(summary = "查询用户详情", description = "根据用户ID查询用户详细信息")
    @GetMapping("/{id}")
    public R<UserDTO> findById(@Parameter(description = "用户ID", required = true) @PathVariable Long id) {
        return R.ok(userAppService.findById(id));
    }

    /**
     * 根据账号查询用户信息
     *
     * @param account 账号
     * @return 用户信息
     */
    @Operation(summary = "根据账号查询用户", description = "根据用户账号查询用户详细信息")
    @GetMapping("/account/{account}")
    public R<UserDTO> findByAccount(@Parameter(description = "用户账号", required = true) @PathVariable String account) {
        return R.ok(userAppService.findByAccount(account));
    }

    /**
     * 根据角色ID查询用户列表
     *
     * @param roleId 角色ID
     * @return 用户列表
     */
    @Operation(summary = "查询角色下的用户", description = "根据角色ID查询该角色关联的所有用户列表")
    @GetMapping("/role/{roleId}")
    public R<List<UserDTO>> findByRoleId(@Parameter(description = "角色ID", required = true) @PathVariable Long roleId) {
        return R.ok(userAppService.findByRoleId(roleId));
    }

    /**
     * 根据租户ID查询用户列表
     *
     * @param tenantId 租户ID
     * @return 用户列表
     */
    @Operation(summary = "查询租户下的用户", description = "根据租户ID查询该租户下的所有用户列表")
    @GetMapping("/tenant/{tenantId}")
    public R<List<UserDTO>> findByTenantId(@Parameter(description = "租户ID", required = true) @PathVariable Long tenantId) {
        return R.ok(userAppService.findByTenantId(tenantId));
    }

    /**
     * 分页查询用户
     * 支持多条件组合查询（账号、姓名、手机号、状态、租户），不受多租户限制
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 用户分页结果
     */
    @Operation(summary = "分页查询用户", description = "支持多条件组合查询（账号、姓名、手机号、状态、租户），不受多租户限制")
    @PostMapping("/page")
    public R<PageResult<UserDTO>> pageQuery(@Valid @RequestBody UserPageQueryReqDTO queryReqDTO) {
        return R.ok(userAppService.pageQuery(queryReqDTO));
    }

    /**
     * 根据关键词模糊查询用户
     * 支持用户名或账号匹配，不传关键词则查询全部，限制返回20条
     *
     * @param keyword 搜索关键词
     * @return 用户列表（最多20条）
     */
    @Operation(summary = "关键词查询用户", description = "根据关键词模糊查询用户，支持用户名或账号匹配，不传关键词则查询全部，限制返回20条")
    @GetMapping("/query")
    public R<List<UserDTO>> query(@Parameter(description = "搜索关键词") @RequestParam(value = "keyword", required = false) String keyword) {
        return R.ok(userAppService.queryUsersByKeyword(keyword));
    }
}