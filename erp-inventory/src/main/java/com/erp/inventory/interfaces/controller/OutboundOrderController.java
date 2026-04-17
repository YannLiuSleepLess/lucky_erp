package com.erp.inventory.interfaces.controller;

import com.erp.common.result.PageResult;
import com.erp.common.result.R;
import com.erp.inventory.application.dto.OutboundOrderReqDTO;
import com.erp.inventory.application.dto.OutboundOrderRespDTO;
import com.erp.inventory.application.dto.req.OutboundOrderPageQueryReqDTO;
import com.erp.inventory.application.dto.resp.OutboundOrderItemDTO;
import com.erp.inventory.application.service.OutboundOrderAppService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 出库单控制器
 * <p>提供其他出库单的RESTful API接口，包括创建、更新、删除、查询、确认和取消等操作</p>
 *
 * @author ERP Team
 */
@Tag(name = "出库管理", description = "其他出库单的创建、确认、取消等库存管理接口")
@RestController
@RequestMapping("/outbound-order")
public class OutboundOrderController {

    private final OutboundOrderAppService outboundOrderAppService;

    public OutboundOrderController(OutboundOrderAppService outboundOrderAppService) {
        this.outboundOrderAppService = outboundOrderAppService;
    }

    @Operation(summary = "创建出库单", description = "创建其他类型的出库单（如领料出库、盘亏出库等）")
    @PostMapping
    public R<Void> create(@Valid @RequestBody OutboundOrderReqDTO reqDTO) {
        outboundOrderAppService.createOutboundOrder(reqDTO);
        return R.ok();
    }

    @Operation(summary = "更新出库单", description = "修改未确认的出库单信息")
    @PutMapping("/{id}")
    public R<Void> update(
            @Parameter(description = "出库单ID", required = true) @PathVariable Long id,
            @Valid @RequestBody OutboundOrderReqDTO reqDTO) {
        reqDTO.setId(id);
        outboundOrderAppService.updateOutboundOrder(reqDTO);
        return R.ok();
    }

    @Operation(summary = "删除出库单", description = "根据出库单ID逻辑删除")
    @DeleteMapping("/{id}")
    public R<Void> delete(@Parameter(description = "出库单ID", required = true) @PathVariable Long id) {
        outboundOrderAppService.deleteOutboundOrder(id);
        return R.ok();
    }

    @Operation(summary = "查询出库单详情", description = "根据出库单ID查询详细信息")
    @GetMapping("/{id}")
    public R<OutboundOrderRespDTO> getById(@Parameter(description = "出库单ID", required = true) @PathVariable Long id) {
        OutboundOrderRespDTO respDTO = outboundOrderAppService.getOutboundOrderById(id);
        return R.ok(respDTO);
    }

    @Operation(summary = "查询所有出库单", description = "查询系统中的所有出库单列表")
    @GetMapping
    public R<List<OutboundOrderRespDTO>> list() {
        List<OutboundOrderRespDTO> list = outboundOrderAppService.getOutboundOrderList();
        return R.ok(list);
    }

    @Operation(summary = "确认出库单", description = "确认出库单，减少库存数量")
    @PostMapping("/{id}/confirm")
    public R<Void> confirm(@Parameter(description = "出库单ID", required = true) @PathVariable Long id) {
        outboundOrderAppService.confirmOutboundOrder(id);
        return R.ok();
    }

    @Operation(summary = "取消出库单", description = "取消出库单，回滚相关数据")
    @PostMapping("/{id}/cancel")
    public R<Void> cancel(@Parameter(description = "出库单ID", required = true) @PathVariable Long id) {
        outboundOrderAppService.cancelOutboundOrder(id);
        return R.ok();
    }

    /**
     * 分页查询出库单
     * <p>
     * 支持按出库单号、销售订单ID、仓库ID、状态、日期范围组合条件查询
     * </p>
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 出库单分页结果
     */
    @Operation(summary = "分页查询出库单", description = "支持按出库单号、销售订单ID、仓库ID、状态、日期范围组合条件查询")
    @PostMapping("/page")
    public R<PageResult<OutboundOrderItemDTO>> pageQuery(@Valid @RequestBody OutboundOrderPageQueryReqDTO queryReqDTO) {
        return R.ok(outboundOrderAppService.pageQuery(queryReqDTO));
    }
}
