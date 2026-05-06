package com.erp.inventory.interfaces.controller;

import com.erp.common.result.PageResult;
import com.erp.common.result.R;
import com.erp.inventory.application.service.InventoryAppService;
import com.erp.inventory.domain.dto.InventoryReqDTO;
import com.erp.inventory.domain.dto.InventoryRespDTO;
import com.erp.inventory.domain.dto.req.InventoryPageQueryReqDTO;
import com.erp.inventory.domain.dto.req.InventoryQueryReqDTO;
import com.erp.inventory.domain.dto.resp.InventoryItemDTO;
import com.erp.inventory.domain.dto.resp.InventoryQueryRespDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 库存管理控制器
 * <p>
 * 提供库存的增删改查、按物料和仓库查询等RESTful API接口。
 * </p>
 */
@Tag(name = "库存管理", description = "库存数量查询、调整等实时库存管理接口")
@RestController
@RequestMapping("/stock")
public class InventoryController {

    private final InventoryAppService inventoryAppService;

    public InventoryController(InventoryAppService inventoryAppService) {
        this.inventoryAppService = inventoryAppService;
    }

    @Operation(summary = "创建库存记录", description = "为指定物料和仓库创建初始库存记录")
    @PostMapping
    public R<Void> create(@Valid @RequestBody InventoryReqDTO reqDTO) {
        inventoryAppService.createInventory(reqDTO);
        return R.ok();
    }

    @Operation(summary = "更新库存记录", description = "修改库存数量等信息")
    @PutMapping("/{id}")
    public R<Void> update(
            @Parameter(description = "库存记录ID", required = true) @PathVariable Long id,
            @Valid @RequestBody InventoryReqDTO reqDTO) {
        reqDTO.setId(id);
        inventoryAppService.updateInventory(reqDTO);
        return R.ok();
    }

    @Operation(summary = "删除库存记录", description = "根据库存记录ID逻辑删除")
    @DeleteMapping("/{id}")
    public R<Void> delete(@Parameter(description = "库存记录ID", required = true) @PathVariable Long id) {
        inventoryAppService.deleteInventory(id);
        return R.ok();
    }

    @Operation(summary = "查询库存详情", description = "根据库存记录ID查询详细信息")
    @GetMapping("/{id}")
    public R<InventoryRespDTO> getById(@Parameter(description = "库存记录ID", required = true) @PathVariable Long id) {
        InventoryRespDTO respDTO = inventoryAppService.getInventoryById(id);
        return R.ok(respDTO);
    }

    @Operation(summary = "查询所有库存", description = "查询系统中的所有库存记录列表")
    @GetMapping
    public R<List<InventoryRespDTO>> list() {
        List<InventoryRespDTO> list = inventoryAppService.getInventoryList();
        return R.ok(list);
    }

    @Operation(summary = "根据物料和仓库查询库存", description = "查询指定物料在指定仓库的库存数量")
    @GetMapping("/material/{materialId}/warehouse/{warehouseId}")
    public R<InventoryRespDTO> getByMaterialIdAndWarehouseId(
            @Parameter(description = "物料ID", required = true) @PathVariable Long materialId,
            @Parameter(description = "仓库ID", required = true) @PathVariable Long warehouseId) {
        InventoryRespDTO respDTO = inventoryAppService.getInventoryByMaterialIdAndWarehouseId(materialId, warehouseId);
        return R.ok(respDTO);
    }

    /**
     * 分页查询库存
     * <p>
     * 支持按物料ID、仓库ID、库存状态、批次号组合条件查询
     * </p>
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 库存分页结果
     */
    @Operation(summary = "分页查询库存", description = "支持按物料ID、仓库ID、库存状态、批次号组合条件查询")
    @PostMapping("/page")
    public R<PageResult<InventoryItemDTO>> pageQuery(@Valid @RequestBody InventoryPageQueryReqDTO queryReqDTO) {
        return R.ok(inventoryAppService.pageQuery(queryReqDTO));
    }

    /**
     * 根据仓库和物料关键字查询库存
     * <p>
     * 支持通过物料编码或名称模糊查询指定仓库的库存
     * </p>
     *
     * @param queryReqDTO 查询请求参数
     * @return 库存列表
     */
    @Operation(summary = "根据仓库和物料查询库存", description = "支持通过物料编码或名称模糊查询指定仓库的库存")
    @PostMapping("/query")
    public R<List<InventoryQueryRespDTO>> queryByWarehouseAndMaterial(@Valid @RequestBody InventoryQueryReqDTO queryReqDTO) {
        return R.ok(inventoryAppService.queryByWarehouseAndMaterial(queryReqDTO));
    }
}
