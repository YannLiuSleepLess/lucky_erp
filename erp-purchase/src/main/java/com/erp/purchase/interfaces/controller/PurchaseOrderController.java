package com.erp.purchase.interfaces.controller;

import com.erp.common.result.PageResult;
import com.erp.common.result.R;
import com.erp.purchase.application.service.PurchaseOrderAppService;
import com.erp.purchase.domain.dto.PurchaseOrderItemDTO;
import com.erp.purchase.domain.dto.PurchaseOrderReqDTO;
import com.erp.purchase.domain.dto.PurchaseOrderRespDTO;
import com.erp.purchase.domain.dto.req.PurchaseOrderPageQueryReqDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 采购订单控制器
 * <p>提供采购订单的RESTful API接口，包括创建、更新、删除、查询、审核、拒绝和完成等操作</p>
 *
 * @author ERP Team
 */
@Tag(name = "采购订单管理", description = "采购订单的创建、审核、完成等全流程管理接口")
@RestController
@RequestMapping("/order")
public class PurchaseOrderController {

    private final PurchaseOrderAppService purchaseOrderAppService;

    /**
     * 构造方法注入
     *
     * @param purchaseOrderAppService 采购订单应用服务
     */
    public PurchaseOrderController(PurchaseOrderAppService purchaseOrderAppService) {
        this.purchaseOrderAppService = purchaseOrderAppService;
    }

    /**
     * 创建采购订单
     *
     * @param reqDTO 采购订单请求DTO
     * @return 操作结果
     */
    @Operation(summary = "创建采购订单", description = "根据采购申请创建正式采购订单，包含供应商、物料、价格等信息")
    @PostMapping
    public R<Void> create(@Valid @RequestBody PurchaseOrderReqDTO reqDTO) {
        purchaseOrderAppService.createPurchaseOrder(reqDTO);
        return R.ok();
    }

    /**
     * 更新采购订单
     *
     * @param reqDTO 采购订单请求DTO
     * @return 操作结果
     */
    @Operation(summary = "更新采购订单", description = "修改未审核的采购订单信息")
    @PutMapping
    public R<Void> update(@Valid @RequestBody PurchaseOrderReqDTO reqDTO) {
        purchaseOrderAppService.updatePurchaseOrder(reqDTO);
        return R.ok();
    }

    /**
     * 删除采购订单
     *
     * @param id 采购订单ID
     * @return 操作结果
     */
    @Operation(summary = "删除采购订单", description = "根据采购订单ID逻辑删除采购订单")
    @DeleteMapping("/{id}")
    public R<Void> delete(@Parameter(description = "采购订单ID", required = true) @PathVariable Long id) {
        purchaseOrderAppService.deletePurchaseOrder(id);
        return R.ok();
    }

    /**
     * 根据ID查询采购订单
     *
     * @param id 采购订单ID
     * @return 采购订单响应DTO
     */
    @Operation(summary = "查询采购订单详情", description = "根据采购订单ID查询详细信息")
    @GetMapping("/{id}")
    public R<PurchaseOrderRespDTO> getById(@Parameter(description = "采购订单ID", required = true) @PathVariable Long id) {
        PurchaseOrderRespDTO respDTO = purchaseOrderAppService.getPurchaseOrderById(id);
        return R.ok(respDTO);
    }

    /**
     * 查询所有采购订单列表
     *
     * @return 采购订单响应DTO列表
     */
    @Operation(summary = "查询所有采购订单", description = "查询系统中的所有采购订单列表")
    @GetMapping
    public R<List<PurchaseOrderRespDTO>> list() {
        List<PurchaseOrderRespDTO> list = purchaseOrderAppService.getPurchaseOrderList();
        return R.ok(list);
    }

    /**
     * 根据供应商ID查询采购订单列表
     *
     * @param supplierId 供应商ID
     * @return 采购订单响应DTO列表
     */
    @Operation(summary = "根据供应商查询采购订单", description = "根据供应商ID查询该供应商的所有采购订单")
    @GetMapping("/supplier/{supplierId}")
    public R<List<PurchaseOrderRespDTO>> getBySupplierId(
            @Parameter(description = "供应商ID", required = true) @PathVariable Long supplierId) {
        List<PurchaseOrderRespDTO> list = purchaseOrderAppService.getPurchaseOrdersBySupplierId(supplierId);
        return R.ok(list);
    }

    /**
     * 根据状态查询采购订单列表
     *
     * @param status 订单状态
     * @return 采购订单响应DTO列表
     */
    @Operation(summary = "根据状态查询采购订单", description = "根据订单状态（0-待审核，1-已审核，2-已完成，3-已拒绝）查询采购订单列表")
    @GetMapping("/status/{status}")
    public R<List<PurchaseOrderRespDTO>> getByStatus(
            @Parameter(description = "订单状态：0-待审核，1-已审核，2-已完成，3-已拒绝", required = true) @PathVariable Integer status) {
        List<PurchaseOrderRespDTO> list = purchaseOrderAppService.getPurchaseOrdersByStatus(status);
        return R.ok(list);
    }

    /**
     * 审核采购订单
     *
     * @param id          采购订单ID
     * @param warehouseId 目标仓库ID
     * @return 操作结果
     */
    @Operation(summary = "审核采购订单", description = "将采购订单状态设置为审核通过，并指定入库仓库")
    @PutMapping("/{id}/audit")
    public R<Void> audit(
            @Parameter(description = "采购订单ID", required = true) @PathVariable Long id,
            @Parameter(description = "目标仓库ID", required = true) @RequestParam Long warehouseId) {
        purchaseOrderAppService.auditPurchaseOrder(id, warehouseId);
        return R.ok();
    }

    /**
     * 拒绝采购订单
     *
     * @param id 采购订单ID
     * @return 操作结果
     */
    @Operation(summary = "拒绝采购订单", description = "将采购订单状态设置为审核拒绝")
    @PutMapping("/{id}/reject")
    public R<Void> reject(@Parameter(description = "采购订单ID", required = true) @PathVariable Long id) {
        purchaseOrderAppService.rejectPurchaseOrder(id);
        return R.ok();
    }

    /**
     * 完成采购订单
     *
     * @param id 采购订单ID
     * @return 操作结果
     */
    @Operation(summary = "完成采购订单", description = "将采购订单状态设置为已完成（所有入库完成后）")
    @PutMapping("/{id}/complete")
    public R<Void> complete(@Parameter(description = "采购订单ID", required = true) @PathVariable Long id) {
        purchaseOrderAppService.completePurchaseOrder(id);
        return R.ok();
    }

    /**
     * 分页查询采购订单
     * 支持按订单号（模糊）、供应商ID、订单状态进行组合查询
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 采购订单分页结果
     */
    @Operation(summary = "分页查询采购订单", description = "支持按订单号（模糊）、供应商ID、订单状态进行组合查询")
    @PostMapping("/page")
    public R<PageResult<PurchaseOrderItemDTO>> pageQuery(@Valid @RequestBody PurchaseOrderPageQueryReqDTO queryReqDTO) {
        return R.ok(purchaseOrderAppService.pageQuery(queryReqDTO));
    }
}
