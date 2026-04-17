package com.erp.purchase.interfaces.controller;

import com.erp.common.result.PageResult;
import com.erp.common.result.R;
import com.erp.purchase.application.dto.StockInItemDTO;
import com.erp.purchase.application.dto.StockInReqDTO;
import com.erp.purchase.application.dto.StockInRespDTO;
import com.erp.purchase.application.dto.req.StockInPageQueryReqDTO;
import com.erp.purchase.application.service.StockInAppService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 采购入库单控制器
 * <p>提供采购入库单的RESTful API接口，包括创建、更新、删除、查询、确认、完成和取消等操作</p>
 *
 * @author ERP Team
 */
@Tag(name = "采购入库管理", description = "采购入库单的创建、确认、完成等库存管理接口")
@RestController
@RequestMapping("/stock-in")
public class StockInController {

    private final StockInAppService stockInAppService;

    /**
     * 构造方法注入
     *
     * @param stockInAppService 采购入库单应用服务
     */
    public StockInController(StockInAppService stockInAppService) {
        this.stockInAppService = stockInAppService;
    }

    /**
     * 创建采购入库单
     *
     * @param reqDTO 采购入库单请求DTO
     * @return 操作结果
     */
    @Operation(summary = "创建采购入库单", description = "根据采购订单创建入库单，记录实际入库的物料和数量")
    @PostMapping
    public R<Void> create(@Valid @RequestBody StockInReqDTO reqDTO) {
        stockInAppService.createStockIn(reqDTO);
        return R.ok();
    }

    /**
     * 更新采购入库单
     *
     * @param reqDTO 采购入库单请求DTO
     * @return 操作结果
     */
    @Operation(summary = "更新采购入库单", description = "修改未确认的采购入库单信息")
    @PutMapping
    public R<Void> update(@Valid @RequestBody StockInReqDTO reqDTO) {
        stockInAppService.updateStockIn(reqDTO);
        return R.ok();
    }

    /**
     * 删除采购入库单
     *
     * @param id 采购入库单ID
     * @return 操作结果
     */
    @Operation(summary = "删除采购入库单", description = "根据采购入库单ID逻辑删除入库单")
    @DeleteMapping("/{id}")
    public R<Void> delete(@Parameter(description = "采购入库单ID", required = true) @PathVariable Long id) {
        stockInAppService.deleteStockIn(id);
        return R.ok();
    }

    /**
     * 根据ID查询采购入库单
     *
     * @param id 采购入库单ID
     * @return 采购入库单响应DTO
     */
    @Operation(summary = "查询采购入库单详情", description = "根据采购入库单ID查询详细信息")
    @GetMapping("/{id}")
    public R<StockInRespDTO> getById(@Parameter(description = "采购入库单ID", required = true) @PathVariable Long id) {
        StockInRespDTO respDTO = stockInAppService.getStockInById(id);
        return R.ok(respDTO);
    }

    /**
     * 查询所有采购入库单列表
     *
     * @return 采购入库单响应DTO列表
     */
    @Operation(summary = "查询所有采购入库单", description = "查询系统中的所有采购入库单列表")
    @GetMapping
    public R<List<StockInRespDTO>> list() {
        List<StockInRespDTO> list = stockInAppService.getStockInList();
        return R.ok(list);
    }

    /**
     * 根据采购订单ID查询采购入库单列表
     *
     * @param purchaseOrderId 采购订单ID
     * @return 采购入库单响应DTO列表
     */
    @Operation(summary = "根据采购订单查询入库单", description = "根据采购订单ID查询该订单的所有入库记录")
    @GetMapping("/purchase-order/{purchaseOrderId}")
    public R<List<StockInRespDTO>> getByPurchaseOrderId(
            @Parameter(description = "采购订单ID", required = true) @PathVariable Long purchaseOrderId) {
        List<StockInRespDTO> list = stockInAppService.getStockInsByPurchaseOrderId(purchaseOrderId);
        return R.ok(list);
    }

    /**
     * 根据供应商ID查询采购入库单列表
     *
     * @param supplierId 供应商ID
     * @return 采购入库单响应DTO列表
     */
    @Operation(summary = "根据供应商查询入库单", description = "根据供应商ID查询该供应商的所有入库记录")
    @GetMapping("/supplier/{supplierId}")
    public R<List<StockInRespDTO>> getBySupplierId(
            @Parameter(description = "供应商ID", required = true) @PathVariable Long supplierId) {
        List<StockInRespDTO> list = stockInAppService.getStockInsBySupplierId(supplierId);
        return R.ok(list);
    }

    /**
     * 根据状态查询采购入库单列表
     *
     * @param status 状态
     * @return 采购入库单响应DTO列表
     */
    @Operation(summary = "根据状态查询入库单", description = "根据入库单状态（0-待确认，1-已确认，2-已完成，3-已取消）查询入库单列表")
    @GetMapping("/status/{status}")
    public R<List<StockInRespDTO>> getByStatus(
            @Parameter(description = "入库单状态：0-待确认，1-已确认，2-已完成，3-已取消", required = true) @PathVariable Integer status) {
        List<StockInRespDTO> list = stockInAppService.getStockInsByStatus(status);
        return R.ok(list);
    }

    /**
     * 根据仓库ID查询采购入库单列表
     *
     * @param warehouseId 仓库ID
     * @return 采购入库单响应DTO列表
     */
    @Operation(summary = "根据仓库查询入库单", description = "根据仓库ID查询该仓库的所有入库记录")
    @GetMapping("/warehouse/{warehouseId}")
    public R<List<StockInRespDTO>> getByWarehouseId(
            @Parameter(description = "仓库ID", required = true) @PathVariable Long warehouseId) {
        List<StockInRespDTO> list = stockInAppService.getStockInsByWarehouseId(warehouseId);
        return R.ok(list);
    }

    /**
     * 确认采购入库单
     *
     * @param id 采购入库单ID
     * @return 操作结果
     */
    @Operation(summary = "确认采购入库单", description = "确认入库单信息，更新库存数量")
    @PutMapping("/{id}/confirm")
    public R<Void> confirm(@Parameter(description = "采购入库单ID", required = true) @PathVariable Long id) {
        stockInAppService.confirmStockIn(id);
        return R.ok();
    }

    /**
     * 完成采购入库单
     *
     * @param id 采购入库单ID
     * @return 操作结果
     */
    @Operation(summary = "完成采购入库单", description = "将入库单状态设置为已完成")
    @PutMapping("/{id}/complete")
    public R<Void> complete(@Parameter(description = "采购入库单ID", required = true) @PathVariable Long id) {
        stockInAppService.completeStockIn(id);
        return R.ok();
    }

    /**
     * 取消采购入库单
     *
     * @param id 采购入库单ID
     * @return 操作结果
     */
    @Operation(summary = "取消采购入库单", description = "取消入库单，回滚相关数据")
    @PutMapping("/{id}/cancel")
    public R<Void> cancel(@Parameter(description = "采购入库单ID", required = true) @PathVariable Long id) {
        stockInAppService.cancelStockIn(id);
        return R.ok();
    }

    /**
     * 分页查询采购入库单
     * 支持按入库单号（模糊）、供应商ID、采购订单ID、仓库ID、状态进行组合查询
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 采购入库单分页结果
     */
    @Operation(summary = "分页查询采购入库单", description = "支持按入库单号（模糊）、供应商ID、采购订单ID、仓库ID、状态进行组合查询")
    @PostMapping("/page")
    public R<PageResult<StockInItemDTO>> pageQuery(@Valid @RequestBody StockInPageQueryReqDTO queryReqDTO) {
        return R.ok(stockInAppService.pageQuery(queryReqDTO));
    }
}
