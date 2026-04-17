package com.erp.auth.interfaces.controller;

import com.erp.auth.application.dto.DeptDTO;
import com.erp.auth.application.dto.DeptItemDTO;
import com.erp.auth.application.dto.req.DeptPageQueryReqDTO;
import com.erp.auth.application.service.DeptAppService;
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
 * 部门管理控制器
 * 提供部门相关的RESTful API接口
 *
 * @author ERP Team
 */
@Tag(name = "部门管理", description = "部门的增删改查、树形结构查询等管理接口")
@RestController
@RequestMapping("/dept")
@RequiredArgsConstructor
public class DeptController {

    private final DeptAppService deptAppService;

    /**
     * 保存部门信息
     *
     * @param dto 部门数据传输对象
     * @return 保存后的部门信息
     */
    @Operation(summary = "创建部门", description = "新增部门信息，包含部门名称、父部门等")
    @PostMapping
    public R<DeptDTO> save(@RequestBody DeptDTO dto) {
        return R.ok(deptAppService.save(dto));
    }

    /**
     * 更新部门信息
     *
     * @param dto 部门数据传输对象
     * @return 更新后的部门信息
     */
    @Operation(summary = "更新部门", description = "修改部门基本信息")
    @PutMapping
    public R<DeptDTO> update(@RequestBody DeptDTO dto) {
        return R.ok(deptAppService.save(dto));
    }

    /**
     * 根据ID删除部门
     *
     * @param id 部门ID
     * @return 操作结果
     */
    @Operation(summary = "删除部门", description = "根据部门ID逻辑删除部门")
    @DeleteMapping("/{id}")
    public R<Void> deleteById(@Parameter(description = "部门ID", required = true) @PathVariable Long id) {
        deptAppService.deleteById(id);
        return R.ok();
    }

    /**
     * 根据ID查询部门信息
     *
     * @param id 部门ID
     * @return 部门信息
     */
    @Operation(summary = "查询部门详情", description = "根据部门ID查询部门详细信息")
    @GetMapping("/{id}")
    public R<DeptDTO> findById(@Parameter(description = "部门ID", required = true) @PathVariable Long id) {
        return R.ok(deptAppService.findById(id));
    }

    /**
     * 根据父部门ID查询子部门列表
     *
     * @param parentId 父部门ID
     * @return 子部门列表
     */
    @Operation(summary = "查询子部门", description = "根据父部门ID查询其下的所有子部门列表")
    @GetMapping("/parent/{parentId}")
    public R<List<DeptDTO>> findByParentId(@Parameter(description = "父部门ID，0表示查询根部门", required = true) @PathVariable Long parentId) {
        return R.ok(deptAppService.findByParentId(parentId));
    }

    /**
     * 查询所有部门列表
     *
     * @return 部门列表
     */
    @Operation(summary = "查询所有部门", description = "查询系统中的所有部门列表（树形结构）")
    @GetMapping
    public R<List<DeptDTO>> findAll() {
        return R.ok(deptAppService.findAll());
    }

    /**
     * 分页查询部门
     * 支持按部门名称模糊查询，同时查询部门及其所有子部门
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 部门分页结果
     */
    @Operation(summary = "分页查询部门", description = "支持按部门名称模糊查询，返回匹配的部门及其所有子部门")
    @PostMapping("/page")
    public R<PageResult<DeptItemDTO>> pageQuery(@Valid @RequestBody DeptPageQueryReqDTO queryReqDTO) {
        return R.ok(deptAppService.pageQuery(queryReqDTO));
    }


}