package com.erp.basic.interfaces.controller;

import com.erp.basic.application.service.MaterialAppService;
import com.erp.basic.domain.dto.*;
import com.erp.basic.domain.dto.req.MaterialPageQueryReqDTO;
import com.erp.basic.domain.dto.req.UnbindSupplierRelationReqDTO;
import com.erp.basic.domain.dto.resp.MaterialSimpleRespDTO;
import com.erp.common.result.PageResult;
import com.erp.common.result.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 物料管理控制器
 * 提供物料的增删改查、分页查询、启用/禁用等功能
 *
 * @author ERP Team
 */
@Tag(name = "物料管理", description = "物料的增删改查、分类查询、启用禁用等管理接口")
@RestController
@RequestMapping("/material")
public class MaterialController {

    private final MaterialAppService materialAppService;

    public MaterialController(MaterialAppService materialAppService) {
        this.materialAppService = materialAppService;
    }

    @Operation(summary = "创建物料", description = "新增物料信息，包含物料编码、名称、规格、分类等")
    @PostMapping
    public R<Void> create(@Valid @RequestBody MaterialReqDTO reqDTO) {
        materialAppService.createMaterial(reqDTO);
        return R.ok();
    }

    @Operation(summary = "更新物料", description = "修改物料基本信息")
    @PutMapping
    public R<Void> update(@Valid @RequestBody MaterialReqDTO reqDTO) {
        materialAppService.updateMaterial(reqDTO);
        return R.ok();
    }

    @Operation(summary = "删除物料", description = "根据物料ID逻辑删除物料")
    @DeleteMapping("/{id}")
    public R<Void> delete(@Parameter(description = "物料ID", required = true) @PathVariable("id") Long id) {
        materialAppService.deleteMaterial(id);
        return R.ok();
    }

    @Operation(summary = "查询物料详情", description = "根据物料ID查询物料详细信息")
    @GetMapping("/{id}")
    public R<MaterialRespDTO> getById(@Parameter(description = "物料ID", required = true) @PathVariable("id") Long id) {
        MaterialRespDTO respDTO = materialAppService.getMaterialById(id);
        return R.ok(respDTO);
    }

    @Operation(summary = "查询所有物料", description = "查询系统中的所有物料列表")
    @GetMapping
    public R<List<MaterialRespDTO>> list() {
        List<MaterialRespDTO> list = materialAppService.getMaterialList();
        return R.ok(list);
    }

    @Operation(summary = "根据分类查询物料", description = "根据物料分类ID查询该分类下的所有物料")
    @GetMapping("/category/{categoryId}")
    public R<List<MaterialRespDTO>> getByCategoryId(@Parameter(description = "物料分类ID", required = true) @PathVariable("categoryId") Long categoryId) {
        List<MaterialRespDTO> list = materialAppService.getMaterialsByCategoryId(categoryId);
        return R.ok(list);
    }

    @Operation(summary = "根据状态查询物料", description = "根据物料状态（0-禁用，1-启用）查询物料列表")
    @GetMapping("/status/{status}")
    public R<List<MaterialRespDTO>> getByStatus(@Parameter(description = "物料状态：0-禁用，1-启用", required = true) @PathVariable("status") Integer status) {
        List<MaterialRespDTO> list = materialAppService.getMaterialsByStatus(status);
        return R.ok(list);
    }

    @Operation(summary = "启用物料", description = "将指定物料状态设置为启用")
    @PutMapping("/{id}/enable")
    public R<Void> enable(@Parameter(description = "物料ID", required = true) @PathVariable("id") Long id) {
        materialAppService.enableMaterial(id);
        return R.ok();
    }

    @Operation(summary = "禁用物料", description = "将指定物料状态设置为禁用")
    @PutMapping("/{id}/disable")
    public R<Void> disable(@Parameter(description = "物料ID", required = true) @PathVariable("id") Long id) {
        materialAppService.disableMaterial(id);
        return R.ok();
    }

    /**
     * 分页查询物料
     * 支持按物料名称（模糊）、物料编码（模糊）、分类、品牌（模糊）、状态进行组合查询
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 物料分页结果
     */
    @Operation(summary = "分页查询物料", description = "支持按物料名称（模糊）、物料编码（模糊）、分类、品牌（模糊）、状态进行组合查询")
    @PostMapping("/page")
    public R<PageResult<MaterialItemDTO>> pageQuery(@Valid @RequestBody MaterialPageQueryReqDTO queryReqDTO) {
        return R.ok(materialAppService.pageQuery(queryReqDTO));
    }

    @Operation(summary = "关键词搜索物料", description = "关键词为空时返回最新20条物料，传关键词时在物料名称和物料编码中模糊匹配（最多20条）")
    @GetMapping("/search")
    public R<List<MaterialRespDTO>> searchByKeyword(@Parameter(description = "搜索关键词") @RequestParam(value = "keyword", required = false) String keyword) {
        List<MaterialRespDTO> list = materialAppService.searchByKeyword(keyword);
        return R.ok(list);
    }

    /**
     * 查询物料的默认供应商ID(供其他服务调用)
     *
     * @param materialId 物料ID
     * @return 默认供应商ID
     */
    @Operation(summary = "查询物料默认供应商", description = "根据物料ID查询其默认供应商ID")
    @GetMapping("/default-supplier")
    public R<Long> getDefaultSupplierId(@Parameter(description = "物料ID", required = true) @RequestParam("materialId") Long materialId) {
        Long supplierId = materialAppService.getDefaultSupplierId(materialId);
        return R.ok(supplierId);
    }

    /**
     * 查询物料与供应商的供应价格(供其他服务调用)
     *
     * @param materialId 物料ID
     * @param supplierId 供应商ID
     * @return 供应价格
     */
    @Operation(summary = "查询供应价格", description = "根据物料ID和供应商ID查询供应价格")
    @GetMapping("/supplier-price")
    public R<BigDecimal> getSupplyPrice(
            @Parameter(description = "物料ID", required = true) @RequestParam("materialId") Long materialId,
            @Parameter(description = "供应商ID", required = true) @RequestParam("supplierId") Long supplierId) {
        BigDecimal price = materialAppService.getSupplyPrice(materialId, supplierId);
        return R.ok(price);
    }

    /**
     * 批量校验物料是否可用指定供应商(供其他服务调用)
     *
     * @param materialIds 物料ID列表
     * @param supplierId  供应商ID
     * @return 不可用的物料ID列表(空表示全部可用)
     */
    @Operation(summary = "校验物料供应商关系", description = "批量校验物料是否可用指定供应商")
    @GetMapping("/validate-supplier")
    public R<List<Long>> validateMaterialSupplier(
            @Parameter(description = "物料ID列表", required = true) @RequestParam("materialIds") List<Long> materialIds,
            @Parameter(description = "供应商ID", required = true) @RequestParam("supplierId") Long supplierId) {
        List<Long> invalidMaterialIds = materialAppService.validateMaterialSupplier(materialIds, supplierId);
        return R.ok(invalidMaterialIds);
    }

    /**
     * 绑定物料供应商关系
     *
     * @param reqDTO 绑定请求参数
     * @return 操作结果
     */
    @Operation(summary = "绑定物料供应商关系", description = "为物料绑定供应商关系，包括供应价格、交货天数等信息。如果关系已存在则更新，不存在则创建")
    @PostMapping("/bind-supplier")
    public R<Void> bindSupplierRelation(@Valid @RequestBody BindSupplierRelationReqDTO reqDTO) {
        materialAppService.bindSupplierRelation(reqDTO);
        return R.ok();
    }

    /**
     * 解除物料供应商关系
     *
     * @param reqDTO 解除绑定请求参数
     * @return 操作结果
     */
    @Operation(summary = "解除物料供应商关系", description = "解除物料与供应商的绑定关系。注意：默认供应商不能直接删除，请先指定新的默认供应商")
    @PostMapping("/unbind-supplier")
    public R<Void> unbindSupplierRelation(@Valid @RequestBody UnbindSupplierRelationReqDTO reqDTO) {
        materialAppService.unbindSupplierRelation(reqDTO);
        return R.ok();
    }

    /**
     * 批量查询物料信息（供其他服务调用）
     *
     * @param materialIds 物料ID列表
     * @return Map<物料ID, 物料信息>
     */
    @Operation(summary = "批量查询物料信息", description = "根据物料ID列表批量查询物料信息，返回Map结构便于快速查找")
    @GetMapping("/batch-query")
    public R<Map<Long, MaterialSimpleRespDTO>> batchQueryMaterials(
            @Parameter(description = "物料ID列表", required = true) @RequestParam("materialIds") List<Long> materialIds) {
        Map<Long, MaterialSimpleRespDTO> result = materialAppService.batchQueryMaterials(materialIds);
        return R.ok(result);
    }

    /**
     * 批量查询物料的默认供应信息（供其他服务调用）
     *
     * @param materialIds 物料ID列表
     * @return Map<物料ID, 默认供应信息>
     */
    @Operation(summary = "批量查询默认供应信息", description = "根据物料ID列表批量查询默认供应商信息，使用SQL联表查询优化性能")
    @GetMapping("/batch-default-supplier-info")
    public R<Map<Long, DefaultSupplierInfoDTO>> batchGetDefaultSupplierInfo(
            @Parameter(description = "物料ID列表", required = true) @RequestParam("materialIds") List<Long> materialIds) {
        Map<Long, DefaultSupplierInfoDTO> result = materialAppService.batchGetDefaultSupplierInfo(materialIds);
        return R.ok(result);
    }
}
