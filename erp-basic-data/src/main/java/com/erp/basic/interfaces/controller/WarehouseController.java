package com.erp.basic.interfaces.controller;

import com.erp.basic.application.service.WarehouseAppService;
import com.erp.basic.domain.dto.WarehouseItemDTO;
import com.erp.basic.domain.dto.WarehouseReqDTO;
import com.erp.basic.domain.dto.WarehouseRespDTO;
import com.erp.basic.domain.dto.req.WarehousePageQueryReqDTO;
import com.erp.common.result.PageResult;
import com.erp.common.result.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 仓库管理控制器
 * <p>
 * 提供仓库的增删改查、状态管理、负责人查询等RESTful API接口。
 * </p>
 */
@Tag(name = "仓库管理", description = "仓库的增删改查、状态管理、负责人查询等管理接口")
@RestController
@RequestMapping("/warehouse")
public class WarehouseController {

    private final WarehouseAppService warehouseAppService;

    public WarehouseController(WarehouseAppService warehouseAppService) {
        this.warehouseAppService = warehouseAppService;
    }

    @Operation(summary = "创建仓库", description = "新增仓库信息，包含仓库名称、地址、负责人等")
    @PostMapping
    public R<Void> create(@Valid @RequestBody WarehouseReqDTO reqDTO) {
        warehouseAppService.createWarehouse(reqDTO);
        return R.ok();
    }

    @Operation(summary = "更新仓库", description = "修改仓库基本信息")
    @PutMapping
    public R<Void> update(@Valid @RequestBody WarehouseReqDTO reqDTO) {
        warehouseAppService.updateWarehouse(reqDTO);
        return R.ok();
    }

    @Operation(summary = "删除仓库", description = "根据仓库ID逻辑删除仓库")
    @DeleteMapping("/{id}")
    public R<Void> delete(@Parameter(description = "仓库ID", required = true) @PathVariable Long id) {
        warehouseAppService.deleteWarehouse(id);
        return R.ok();
    }

    @Operation(summary = "查询仓库详情", description = "根据仓库ID查询仓库详细信息")
    @GetMapping("/{id}")
    public R<WarehouseRespDTO> getById(@Parameter(description = "仓库ID", required = true) @PathVariable Long id) {
        WarehouseRespDTO respDTO = warehouseAppService.getWarehouseById(id);
        return R.ok(respDTO);
    }

    @Operation(summary = "查询所有仓库", description = "查询系统中的所有仓库列表")
    @GetMapping
    public R<List<WarehouseRespDTO>> list() {
        List<WarehouseRespDTO> list = warehouseAppService.getWarehouseList();
        return R.ok(list);
    }

    @Operation(summary = "根据状态查询仓库", description = "根据仓库状态（0-禁用，1-启用）查询仓库列表")
    @GetMapping("/status/{status}")
    public R<List<WarehouseRespDTO>> getByStatus(@Parameter(description = "仓库状态：0-禁用，1-启用", required = true) @PathVariable Integer status) {
        List<WarehouseRespDTO> list = warehouseAppService.getWarehousesByStatus(status);
        return R.ok(list);
    }

    @Operation(summary = "根据负责人查询仓库", description = "根据负责人ID查询其管理的所有仓库列表")
    @GetMapping("/manager/{managerId}")
    public R<List<WarehouseRespDTO>> getByManagerId(@Parameter(description = "负责人ID", required = true) @PathVariable Long managerId) {
        List<WarehouseRespDTO> list = warehouseAppService.getWarehousesByManagerId(managerId);
        return R.ok(list);
    }

    @Operation(summary = "启用仓库", description = "将指定仓库状态设置为启用")
    @PutMapping("/{id}/enable")
    public R<Void> enable(@Parameter(description = "仓库ID", required = true) @PathVariable Long id) {
        warehouseAppService.enableWarehouse(id);
        return R.ok();
    }

    @Operation(summary = "禁用仓库", description = "将指定仓库状态设置为禁用")
    @PutMapping("/{id}/disable")
    public R<Void> disable(@Parameter(description = "仓库ID", required = true) @PathVariable Long id) {
        warehouseAppService.disableWarehouse(id);
        return R.ok();
    }

    /**
     * 分页查询仓库
     * 支持按仓库名称（模糊）、状态进行组合查询
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 仓库分页结果
     */
    @Operation(summary = "分页查询仓库", description = "支持按仓库名称（模糊）、状态进行组合查询")
    @PostMapping("/page")
    public R<PageResult<WarehouseItemDTO>> pageQuery(@Valid @RequestBody WarehousePageQueryReqDTO queryReqDTO) {
        return R.ok(warehouseAppService.pageQuery(queryReqDTO));
    }

    /**
     * 批量查询仓库信息（供其他服务调用）
     *
     * @param warehouseIds 仓库ID列表
     * @return Map<仓库ID, 仓库信息>
     */
    @Operation(summary = "批量查询仓库信息", description = "根据仓库ID列表批量查询仓库信息，返回Map结构便于快速查找")
    @GetMapping("/batch-query")
    public R<Map<Long, WarehouseAppService.WarehouseInfoDTO>> batchQueryWarehouses(
            @Parameter(description = "仓库ID列表", required = true) @RequestParam("warehouseIds") List<Long> warehouseIds) {
        Map<Long, WarehouseAppService.WarehouseInfoDTO> result = warehouseAppService.batchQueryWarehouses(warehouseIds);
        return R.ok(result);
    }

    /**
     * 根据关键字搜索仓库
     * 当关键字为空时返回最新20条仓库，传关键字时在仓库名称和仓库编码中模糊匹配（最多20条）
     *
     * @param keyword 搜索关键字
     * @return 仓库列表
     */
    @Operation(summary = "关键字搜索仓库", description = "关键字为空时返回最新20条仓库，传关键字时在仓库名称和仓库编码中模糊匹配（最多20条）")
    @GetMapping("/search")
    public R<List<WarehouseItemDTO>> searchByKeyword(@Parameter(description = "搜索关键字") @RequestParam(value = "keyword", required = false) String keyword) {
        List<WarehouseItemDTO> list = warehouseAppService.searchByKeyword(keyword);
        return R.ok(list);
    }

    /**
     * 查询仓库名称（供其他服务调用）
     *
     * @param warehouseId 仓库ID
     * @return 仓库名称
     */
    @Operation(summary = "查询仓库名称", description = "根据仓库ID查询仓库名称，仅返回启用状态的仓库")
    @GetMapping("/name")
    public R<String> getWarehouseName(@Parameter(description = "仓库ID", required = true) @RequestParam("warehouseId") Long warehouseId) {
        String warehouseName = warehouseAppService.getWarehouseName(warehouseId);
        return R.ok(warehouseName);
    }
}
