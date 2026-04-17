package com.erp.basic.interfaces.controller;

import com.erp.basic.application.dto.SupplierItemDTO;
import com.erp.basic.application.dto.SupplierReqDTO;
import com.erp.basic.application.dto.SupplierRespDTO;
import com.erp.basic.application.dto.req.SupplierPageQueryReqDTO;
import com.erp.basic.application.service.SupplierAppService;
import com.erp.common.result.PageResult;
import com.erp.common.result.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 供应商管理控制器
 * <p>
 * 提供供应商的增删改查、状态管理等RESTful API接口。
 * </p>
 */
@Tag(name = "供应商管理", description = "供应商的增删改查、合作状态管理、分页查询等管理接口")
@RestController
@RequestMapping("/supplier")
public class SupplierController {

    private final SupplierAppService supplierAppService;

    public SupplierController(SupplierAppService supplierAppService) {
        this.supplierAppService = supplierAppService;
    }

    /**
     * 创建供应商
     *
     * @param reqDTO 供应商请求DTO
     * @return 统一响应结果
     */
    @Operation(summary = "创建供应商", description = "新增供应商信息，包含供应商名称、联系方式、合作状态等")
    @PostMapping
    public R<Void> create(@Valid @RequestBody SupplierReqDTO reqDTO) {
        supplierAppService.createSupplier(reqDTO);
        return R.ok();
    }

    /**
     * 更新供应商
     *
     * @param reqDTO 供应商请求DTO
     * @return 统一响应结果
     */
    @Operation(summary = "更新供应商", description = "修改供应商基本信息")
    @PutMapping
    public R<Void> update(@Valid @RequestBody SupplierReqDTO reqDTO) {
        supplierAppService.updateSupplier(reqDTO);
        return R.ok();
    }

    /**
     * 删除供应商
     *
     * @param id 供应商ID
     * @return 统一响应结果
     */
    @Operation(summary = "删除供应商", description = "根据供应商ID逻辑删除供应商")
    @DeleteMapping("/{id}")
    public R<Void> delete(@Parameter(description = "供应商ID", required = true) @PathVariable("id") Long id) {
        supplierAppService.deleteSupplier(id);
        return R.ok();
    }

    /**
     * 根据ID获取供应商
     *
     * @param id 供应商ID
     * @return 供应商响应DTO
     */
    @Operation(summary = "查询供应商详情", description = "根据供应商ID查询供应商详细信息")
    @GetMapping("/{id}")
    public R<SupplierRespDTO> getById(@Parameter(description = "供应商ID", required = true) @PathVariable("id") Long id) {
        SupplierRespDTO respDTO = supplierAppService.getSupplierById(id);
        return R.ok(respDTO);
    }

    /**
     * 获取供应商列表
     *
     * @return 供应商响应DTO列表
     */
    @Operation(summary = "查询所有供应商", description = "查询系统中的所有供应商列表")
    @GetMapping
    public R<List<SupplierRespDTO>> list() {
        List<SupplierRespDTO> list = supplierAppService.getSupplierList();
        return R.ok(list);
    }

    /**
     * 根据状态获取供应商
     *
     * @param status 状态
     * @return 供应商响应DTO列表
     */
    @Operation(summary = "根据状态查询供应商", description = "根据供应商状态（0-禁用，1-启用）查询供应商列表")
    @GetMapping("/status/{status}")
    public R<List<SupplierRespDTO>> getByStatus(@Parameter(description = "供应商状态：0-禁用，1-启用", required = true) @PathVariable("status") Integer status) {
        List<SupplierRespDTO> list = supplierAppService.getSuppliersByStatus(status);
        return R.ok(list);
    }

    /**
     * 启用供应商
     *
     * @param id 供应商ID
     * @return 统一响应结果
     */
    @Operation(summary = "启用供应商", description = "将指定供应商状态设置为启用")
    @PutMapping("/{id}/enable")
    public R<Void> enable(@Parameter(description = "供应商ID", required = true) @PathVariable("id") Long id) {
        supplierAppService.enableSupplier(id);
        return R.ok();
    }

    /**
     * 禁用供应商
     *
     * @param id 供应商ID
     * @return 统一响应结果
     */
    @Operation(summary = "禁用供应商", description = "将指定供应商状态设置为禁用")
    @PutMapping("/{id}/disable")
    public R<Void> disable(@Parameter(description = "供应商ID", required = true) @PathVariable("id") Long id) {
        supplierAppService.disableSupplier(id);
        return R.ok();
    }

    /**
     * 分页查询供应商
     * <p>
     * 支持按供应商名称（模糊查询）、合作状态、信用等级、状态组合条件查询
     * </p>
     *
     * @param reqDTO 分页查询请求参数
     * @return 供应商分页结果
     */
    @Operation(summary = "分页查询供应商", description = "支持按供应商名称（模糊）、合作状态、信用等级、状态组合条件查询")
    @PostMapping("/page")
    public R<PageResult<SupplierItemDTO>> pageQuery(@Valid @RequestBody SupplierPageQueryReqDTO reqDTO) {
        return R.ok(supplierAppService.pageQuerySuppliers(reqDTO));
    }

    /**
     * 条件查询供应商
     * <p>
     * 根据关键词模糊查询供应商，支持供应商编码或名称匹配。
     * 不传keyword则查询全部，限制返回20条
     * </p>
     *
     * @param keyword 搜索关键词
     * @return 供应商列表（最多20条）
     */
    @Operation(summary = "条件查询供应商", description = "根据关键词模糊查询供应商，支持供应商编码或名称匹配。不传keyword则查询全部，限制返回20条")
    @GetMapping("/query")
    public R<List<SupplierItemDTO>> query(@Parameter(description = "搜索关键词") @RequestParam(value = "keyword", required = false) String keyword) {
        return R.ok(supplierAppService.querySuppliersByKeyword(keyword));
    }

    /**
     * 查询供应商名称（供其他微服务调用）
     *
     * @param supplierId 供应商ID
     * @return 供应商名称
     */
    @Operation(summary = "查询供应商名称", description = "根据供应商ID查询供应商名称，供其他微服务调用")
    @GetMapping("/name")
    public R<String> getSupplierName(@Parameter(description = "供应商ID", required = true) @RequestParam("supplierId") Long supplierId) {
        String supplierName = supplierAppService.getSupplierName(supplierId);
        return R.ok(supplierName);
    }
}
