package com.erp.sale.interfaces.controller;

import com.erp.common.result.PageResult;
import com.erp.common.result.R;
import com.erp.sale.application.service.SaleOrderAppService;
import com.erp.sale.domain.dto.req.SaleOrderPageQueryReqDTO;
import com.erp.sale.domain.dto.req.SaleOrderReqDTO;
import com.erp.sale.domain.dto.resp.SaleOrderItemDTO;
import com.erp.sale.domain.dto.resp.SaleOrderRespDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 销售订单控制器
 * <p>提供销售订单的RESTful API接口，包括创建、查询、更新、删除和审核等功能</p>
 *
 * @author ERP Team
 */
@Tag(name = "销售订单管理", description = "销售订单的创建、审核、查询等全流程管理接口")
@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
public class SaleOrderController {
    private final SaleOrderAppService saleOrderAppService;

    /**
     * 创建销售订单
     *
     * @param reqDTO 销售订单请求DTO
     * @return 统一响应结果，包含销售订单响应DTO
     */
    @Operation(summary = "创建销售订单", description = "创建正式销售订单，包含客户、物料、价格、交货日期等信息")
    @PostMapping
    public R<SaleOrderRespDTO> createOrder(@Valid @RequestBody SaleOrderReqDTO reqDTO) {
        SaleOrderRespDTO respDTO = saleOrderAppService.createOrder(reqDTO);
        return R.ok(respDTO);
    }

    /**
     * 根据ID查询销售订单
     *
     * @param id 订单ID
     * @return 统一响应结果，包含销售订单响应DTO
     */
    @Operation(summary = "查询销售订单详情", description = "根据订单ID查询详细信息")
    @GetMapping("/{id}")
    public R<SaleOrderRespDTO> getOrderById(@Parameter(description = "订单ID", required = true) @PathVariable Long id) {
        SaleOrderRespDTO respDTO = saleOrderAppService.getOrderById(id);
        return R.ok(respDTO);
    }

    /**
     * 根据客户ID查询销售订单列表
     *
     * @param customerId 客户ID
     * @return 统一响应结果，包含销售订单响应DTO列表
     */
    @Operation(summary = "根据客户查询销售订单", description = "根据客户ID查询该客户的所有销售订单")
    @GetMapping("/customer/{customerId}")
    public R<List<SaleOrderRespDTO>> getOrdersByCustomerId(
            @Parameter(description = "客户ID", required = true) @PathVariable Long customerId) {
        List<SaleOrderRespDTO> respDTOs = saleOrderAppService.getOrdersByCustomerId(customerId);
        return R.ok(respDTOs);
    }

    /**
     * 根据状态查询销售订单列表
     *
     * @param status 订单状态
     * @return 统一响应结果，包含销售订单响应DTO列表
     */
    @Operation(summary = "根据状态查询销售订单", description = "根据订单状态（0-待审核，1-已审核，2-已完成，3-已取消）查询销售订单列表")
    @GetMapping("/status/{status}")
    public R<List<SaleOrderRespDTO>> getOrdersByStatus(
            @Parameter(description = "订单状态：0-待审核，1-已审核，2-已完成，3-已取消", required = true) @PathVariable Integer status) {
        List<SaleOrderRespDTO> respDTOs = saleOrderAppService.getOrdersByStatus(status);
        return R.ok(respDTOs);
    }

    /**
     * 更新销售订单
     *
     * @param reqDTO 销售订单请求DTO
     * @return 统一响应结果，包含销售订单响应DTO
     */
    @Operation(summary = "更新销售订单", description = "修改未审核的销售订单信息")
    @PutMapping
    public R<SaleOrderRespDTO> updateOrder(@Valid @RequestBody SaleOrderReqDTO reqDTO) {
        SaleOrderRespDTO respDTO = saleOrderAppService.updateOrder(reqDTO);
        return R.ok(respDTO);
    }

    /**
     * 删除销售订单
     *
     * @param id 订单ID
     * @return 统一响应结果
     */
    @Operation(summary = "删除销售订单", description = "根据订单ID逻辑删除销售订单")
    @DeleteMapping("/{id}")
    public R<Void> deleteOrder(@Parameter(description = "订单ID", required = true) @PathVariable Long id) {
        saleOrderAppService.deleteOrder(id);
        return R.ok();
    }

    /**
     * 审核通过销售订单
     *
     * @param id 订单ID
     * @return 统一响应结果，包含销售订单响应DTO
     */
    @Operation(summary = "审核通过销售订单", description = "对销售订单进行审核并通过，需指定出库仓库")
    @PutMapping("/{id}/approve")
    public R<SaleOrderRespDTO> approveOrder(
            @Parameter(description = "订单ID", required = true) @PathVariable Long id,
            @Parameter(description = "仓库ID", required = true) @RequestParam Long warehouseId) {
        SaleOrderRespDTO respDTO = saleOrderAppService.approveOrder(id, warehouseId);
        return R.ok(respDTO);
    }

    /**
     * 审核拒绝销售订单
     *
     * @param id 订单ID
     * @return 统一响应结果，包含销售订单响应DTO
     */
    @Operation(summary = "审核拒绝销售订单", description = "对销售订单进行审核并拒绝")
    @PutMapping("/{id}/reject")
    public R<SaleOrderRespDTO> rejectOrder(
            @Parameter(description = "订单ID", required = true) @PathVariable Long id) {
        SaleOrderRespDTO respDTO = saleOrderAppService.rejectOrder(id);
        return R.ok(respDTO);
    }

    /**
     * 分页查询销售订单
     * <p>支持按订单编号（模糊）、客户ID、状态进行组合查询</p>
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 销售订单分页结果
     */
    @Operation(summary = "分页查询销售订单", description = "支持按订单编号（模糊）、客户ID、状态进行组合查询")
    @PostMapping("/page")
    public R<PageResult<SaleOrderItemDTO>> pageQuery(@Valid @RequestBody SaleOrderPageQueryReqDTO queryReqDTO) {
        return R.ok(saleOrderAppService.pageQuery(queryReqDTO));
    }
}
