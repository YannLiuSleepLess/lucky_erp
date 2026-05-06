package com.erp.inventory.interfaces.controller;

import com.erp.common.result.PageResult;
import com.erp.common.result.R;
import com.erp.inventory.application.service.TransferOrderAppService;
import com.erp.inventory.domain.dto.TransferOrderReqDTO;
import com.erp.inventory.domain.dto.TransferOrderRespDTO;
import com.erp.inventory.domain.dto.req.TransferOrderPageQueryReqDTO;
import com.erp.inventory.domain.dto.resp.TransferOrderItemDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 调拨单控制器
 * <p>提供库存调拨单的RESTful API接口，包括创建、更新、删除、查询、确认和取消等操作</p>
 *
 * @author ERP Team
 */
@Tag(name = "调拨管理", description = "库存调拨单的创建、确认、取消等仓库间调拨接口")
@RestController
@RequestMapping("/transfer-order")
public class TransferOrderController {

    private final TransferOrderAppService transferOrderAppService;

    public TransferOrderController(TransferOrderAppService transferOrderAppService) {
        this.transferOrderAppService = transferOrderAppService;
    }

    @Operation(summary = "创建调拨单", description = "创建仓库间的库存调拨单，指定源仓库和目标仓库")
    @PostMapping
    public R<Void> create(@Valid @RequestBody TransferOrderReqDTO reqDTO) {
        transferOrderAppService.createTransferOrder(reqDTO);
        return R.ok();
    }

    @Operation(summary = "更新调拨单", description = "修改未确认的调拨单信息")
    @PutMapping("/{id}")
    public R<Void> update(
            @Parameter(description = "调拨单ID", required = true) @PathVariable Long id,
            @Valid @RequestBody TransferOrderReqDTO reqDTO) {
        reqDTO.setId(id);
        transferOrderAppService.updateTransferOrder(reqDTO);
        return R.ok();
    }

    @Operation(summary = "删除调拨单", description = "根据调拨单ID逻辑删除")
    @DeleteMapping("/{id}")
    public R<Void> delete(@Parameter(description = "调拨单ID", required = true) @PathVariable Long id) {
        transferOrderAppService.deleteTransferOrder(id);
        return R.ok();
    }

    @Operation(summary = "查询调拨单详情", description = "根据调拨单ID查询详细信息")
    @GetMapping("/{id}")
    public R<TransferOrderRespDTO> getById(@Parameter(description = "调拨单ID", required = true) @PathVariable Long id) {
        TransferOrderRespDTO respDTO = transferOrderAppService.getTransferOrderById(id);
        return R.ok(respDTO);
    }

    @Operation(summary = "查询所有调拨单", description = "查询系统中的所有调拨单列表")
    @GetMapping
    public R<List<TransferOrderRespDTO>> list() {
        List<TransferOrderRespDTO> list = transferOrderAppService.getTransferOrderList();
        return R.ok(list);
    }

    @Operation(summary = "确认调拨单", description = "确认调拨单，从源仓库减少库存，向目标仓库增加库存")
    @PostMapping("/{id}/confirm")
    public R<Void> confirm(@Parameter(description = "调拨单ID", required = true) @PathVariable Long id) {
        transferOrderAppService.confirmTransferOrder(id);
        return R.ok();
    }

    @Operation(summary = "取消调拨单", description = "取消调拨单，回滚相关数据")
    @PostMapping("/{id}/cancel")
    public R<Void> cancel(@Parameter(description = "调拨单ID", required = true) @PathVariable Long id) {
        transferOrderAppService.cancelTransferOrder(id);
        return R.ok();
    }

    @Operation(summary = "分页查询调拨单", description = "根据条件分页查询调拨单列表，支持调拨单号、源仓库、目标仓库、状态、日期范围等条件")
    @PostMapping("/page")
    public R<PageResult<TransferOrderItemDTO>> pageQuery(@Valid @RequestBody TransferOrderPageQueryReqDTO queryReqDTO) {
        PageResult<TransferOrderItemDTO> pageResult = transferOrderAppService.pageQueryTransferOrder(queryReqDTO);
        return R.ok(pageResult);
    }
}
