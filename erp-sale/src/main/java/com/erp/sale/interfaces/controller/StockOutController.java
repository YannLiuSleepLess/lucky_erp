package com.erp.sale.interfaces.controller;

import com.erp.common.result.PageResult;
import com.erp.common.result.R;
import com.erp.sale.application.dto.req.StockOutPageQueryReqDTO;
import com.erp.sale.application.dto.req.StockOutReqDTO;
import com.erp.sale.application.dto.resp.StockOutItemDTO;
import com.erp.sale.application.dto.resp.StockOutRespDTO;
import com.erp.sale.application.service.StockOutAppService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 销售出库单控制器
 * <p>提供销售出库单的RESTful API接口，包括创建、查询、更新和删除等功能</p>
 *
 * @author ERP Team
 */
@Tag(name = "销售出库管理", description = "销售出库单的创建、查询、更新等库存管理接口")
@RestController
@RequestMapping("/stock-out")
@RequiredArgsConstructor
public class StockOutController {
    private final StockOutAppService stockOutAppService;

    /**
     * 创建销售出库单
     *
     * @param reqDTO 销售出库单请求DTO
     * @return 统一响应结果，包含销售出库单响应DTO
     */
    @Operation(summary = "创建销售出库单", description = "根据销售订单创建出库单，记录实际出库的物料和数量")
    @PostMapping
    public R<StockOutRespDTO> createStockOut(@Valid @RequestBody StockOutReqDTO reqDTO) {
        StockOutRespDTO respDTO = stockOutAppService.createStockOut(reqDTO);
        return R.ok(respDTO);
    }

    /**
     * 根据ID查询销售出库单
     *
     * @param id 出库单ID
     * @return 统一响应结果，包含销售出库单响应DTO
     */
    @Operation(summary = "查询出库单详情", description = "根据出库单ID查询详细信息")
    @GetMapping("/{id}")
    public R<StockOutRespDTO> getStockOutById(@Parameter(description = "出库单ID", required = true) @PathVariable Long id) {
        StockOutRespDTO respDTO = stockOutAppService.getStockOutById(id);
        return R.ok(respDTO);
    }

    /**
     * 根据客户ID查询销售出库单列表
     *
     * @param customerId 客户ID
     * @return 统一响应结果，包含销售出库单响应DTO列表
     */
    @Operation(summary = "根据客户查询出库单", description = "根据客户ID查询该客户的所有出库记录")
    @GetMapping("/customer/{customerId}")
    public R<List<StockOutRespDTO>> getStockOutsByCustomerId(
            @Parameter(description = "客户ID", required = true) @PathVariable Long customerId) {
        List<StockOutRespDTO> respDTOs = stockOutAppService.getStockOutsByCustomerId(customerId);
        return R.ok(respDTOs);
    }

    /**
     * 根据销售订单ID查询销售出库单列表
     *
     * @param saleOrderId 销售订单ID
     * @return 统一响应结果，包含销售出库单响应DTO列表
     */
    @Operation(summary = "根据销售订单查询出库单", description = "根据销售订单ID查询该订单的所有出库记录")
    @GetMapping("/sale-order/{saleOrderId}")
    public R<List<StockOutRespDTO>> getStockOutsBySaleOrderId(
            @Parameter(description = "销售订单ID", required = true) @PathVariable Long saleOrderId) {
        List<StockOutRespDTO> respDTOs = stockOutAppService.getStockOutsBySaleOrderId(saleOrderId);
        return R.ok(respDTOs);
    }

    /**
     * 根据状态查询销售出库单列表
     *
     * @param status 出库单状态
     * @return 统一响应结果，包含销售出库单响应DTO列表
     */
    @Operation(summary = "根据状态查询出库单", description = "根据出库单状态（0-待出库，1-已出库，2-已完成，3-已取消）查询出库单列表")
    @GetMapping("/status/{status}")
    public R<List<StockOutRespDTO>> getStockOutsByStatus(
            @Parameter(description = "出库单状态：0-待出库，1-已出库，2-已完成，3-已取消", required = true) @PathVariable Integer status) {
        List<StockOutRespDTO> respDTOs = stockOutAppService.getStockOutsByStatus(status);
        return R.ok(respDTOs);
    }

    /**
     * 更新销售出库单
     *
     * @param reqDTO 销售出库单请求DTO
     * @return 统一响应结果，包含销售出库单响应DTO
     */
    @Operation(summary = "更新销售出库单", description = "修改未出库的销售出库单信息")
    @PutMapping
    public R<StockOutRespDTO> updateStockOut(@Valid @RequestBody StockOutReqDTO reqDTO) {
        StockOutRespDTO respDTO = stockOutAppService.updateStockOut(reqDTO);
        return R.ok(respDTO);
    }

    /**
     * 删除销售出库单
     *
     * @param id 出库单ID
     * @return 统一响应结果
     */
    @Operation(summary = "删除销售出库单", description = "根据出库单ID逻辑删除出库单")
    @DeleteMapping("/{id}")
    public R<Void> deleteStockOut(@Parameter(description = "出库单ID", required = true) @PathVariable Long id) {
        stockOutAppService.deleteStockOut(id);
        return R.ok();
    }

    /**
     * 分页查询销售出库单
     * <p>支持按出库单编号（模糊）、客户ID、销售订单ID、仓库ID、状态进行组合查询</p>
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 销售出库单分页结果
     */
    @Operation(summary = "分页查询销售出库单", description = "支持按出库单编号（模糊）、客户ID、销售订单ID、仓库ID、状态进行组合查询")
    @PostMapping("/page")
    public R<PageResult<StockOutItemDTO>> pageQuery(@Valid @RequestBody StockOutPageQueryReqDTO queryReqDTO) {
        return R.ok(stockOutAppService.pageQuery(queryReqDTO));
    }
}
