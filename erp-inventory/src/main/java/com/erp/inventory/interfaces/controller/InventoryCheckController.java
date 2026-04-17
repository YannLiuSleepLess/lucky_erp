package com.erp.inventory.interfaces.controller;

import com.erp.common.result.PageResult;
import com.erp.common.result.R;
import com.erp.inventory.application.dto.InventoryCheckReqDTO;
import com.erp.inventory.application.dto.InventoryCheckRespDTO;
import com.erp.inventory.application.dto.req.InventoryCheckPageQueryReqDTO;
import com.erp.inventory.application.service.InventoryCheckAppService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 盘点单控制器
 * <p>提供库存盘点单的RESTful API接口，包括创建、更新、删除、查询和确认等操作</p>
 *
 * @author ERP Team
 */
@Tag(name = "盘点管理", description = "库存盘点单的创建、确认等库存核对接口")
@RestController
@RequestMapping("/check")
public class InventoryCheckController {

    private final InventoryCheckAppService inventoryCheckAppService;

    public InventoryCheckController(InventoryCheckAppService inventoryCheckAppService) {
        this.inventoryCheckAppService = inventoryCheckAppService;
    }

    @Operation(summary = "创建盘点单", description = "创建库存盘点单，记录实际盘点数量")
    @PostMapping
    public R<Void> create(@Valid @RequestBody InventoryCheckReqDTO reqDTO) {
        inventoryCheckAppService.createInventoryCheck(reqDTO);
        return R.ok();
    }

    @Operation(summary = "更新盘点单", description = "修改未确认的盘点单信息")
    @PutMapping("/{id}")
    public R<Void> update(
            @Parameter(description = "盘点单ID", required = true) @PathVariable Long id,
            @Valid @RequestBody InventoryCheckReqDTO reqDTO) {
        reqDTO.setId(id);
        inventoryCheckAppService.updateInventoryCheck(reqDTO);
        return R.ok();
    }

    @Operation(summary = "删除盘点单", description = "根据盘点单ID逻辑删除")
    @DeleteMapping("/{id}")
    public R<Void> delete(@Parameter(description = "盘点单ID", required = true) @PathVariable Long id) {
        inventoryCheckAppService.deleteInventoryCheck(id);
        return R.ok();
    }

    @Operation(summary = "查询盘点单详情", description = "根据盘点单ID查询详细信息，包含盘盈盘亏情况")
    @GetMapping("/{id}")
    public R<InventoryCheckRespDTO> getById(@Parameter(description = "盘点单ID", required = true) @PathVariable Long id) {
        InventoryCheckRespDTO respDTO = inventoryCheckAppService.getInventoryCheckById(id);
        return R.ok(respDTO);
    }

    @Operation(summary = "查询所有盘点单", description = "查询系统中的所有盘点单列表")
    @GetMapping
    public R<List<InventoryCheckRespDTO>> list() {
        List<InventoryCheckRespDTO> list = inventoryCheckAppService.getInventoryCheckList();
        return R.ok(list);
    }

    @Operation(summary = "确认盘点单", description = "确认盘点结果，根据盘盈盘亏调整库存数量")
    @PostMapping("/{id}/confirm")
    public R<Void> confirm(@Parameter(description = "盘点单ID", required = true) @PathVariable Long id) {
        inventoryCheckAppService.confirmInventoryCheck(id);
        return R.ok();
    }

    @Operation(summary = "分页查询盘点单", description = "根据条件分页查询盘点单列表，支持盘点单号、仓库、状态、日期范围等条件")
    @PostMapping("/page")
    public R<PageResult<InventoryCheckRespDTO>> pageQuery(@Valid @RequestBody InventoryCheckPageQueryReqDTO queryReqDTO) {
        PageResult<InventoryCheckRespDTO> pageResult = inventoryCheckAppService.pageQueryInventoryCheck(queryReqDTO);
        return R.ok(pageResult);
    }
}
