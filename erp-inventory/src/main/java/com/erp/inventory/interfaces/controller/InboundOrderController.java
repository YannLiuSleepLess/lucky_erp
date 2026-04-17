package com.erp.inventory.interfaces.controller;

import com.erp.common.result.PageResult;
import com.erp.common.result.R;
import com.erp.inventory.application.dto.InboundOrderReqDTO;
import com.erp.inventory.application.dto.InboundOrderRespDTO;
import com.erp.inventory.application.dto.req.InboundOrderPageQueryReqDTO;
import com.erp.inventory.application.dto.resp.InboundOrderItemDTO;
import com.erp.inventory.application.service.InboundOrderAppService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 入库单控制器
 * <p>提供其他入库单的RESTful API接口，包括创建、更新、删除、查询、确认和取消等操作</p>
 *
 * @author ERP Team
 */
@Tag(name = "入库管理", description = "其他入库单的创建、确认、取消等库存管理接口")
@RestController
@RequestMapping("/inbound-order")
public class InboundOrderController {

    private final InboundOrderAppService inboundOrderAppService;

    public InboundOrderController(InboundOrderAppService inboundOrderAppService) {
        this.inboundOrderAppService = inboundOrderAppService;
    }

    @Operation(summary = "创建入库单", description = "创建其他类型的入库单（如退货入库、盘盈入库等）")
    @PostMapping
    public R<Void> create(@Valid @RequestBody InboundOrderReqDTO reqDTO) {
        inboundOrderAppService.createInboundOrder(reqDTO);
        return R.ok();
    }

    @Operation(summary = "更新入库单", description = "修改未确认的入库单信息")
    @PutMapping("/{id}")
    public R<Void> update(
            @Parameter(description = "入库单ID", required = true) @PathVariable Long id,
            @Valid @RequestBody InboundOrderReqDTO reqDTO) {
        reqDTO.setId(id);
        inboundOrderAppService.updateInboundOrder(reqDTO);
        return R.ok();
    }

    @Operation(summary = "删除入库单", description = "根据入库单ID逻辑删除")
    @DeleteMapping("/{id}")
    public R<Void> delete(@Parameter(description = "入库单ID", required = true) @PathVariable Long id) {
        inboundOrderAppService.deleteInboundOrder(id);
        return R.ok();
    }

    @Operation(summary = "查询入库单详情", description = "根据入库单ID查询详细信息")
    @GetMapping("/{id}")
    public R<InboundOrderRespDTO> getById(@Parameter(description = "入库单ID", required = true) @PathVariable Long id) {
        InboundOrderRespDTO respDTO = inboundOrderAppService.getInboundOrderById(id);
        return R.ok(respDTO);
    }

    @Operation(summary = "查询所有入库单", description = "查询系统中的所有入库单列表")
    @GetMapping
    public R<List<InboundOrderRespDTO>> list() {
        List<InboundOrderRespDTO> list = inboundOrderAppService.getInboundOrderList();
        return R.ok(list);
    }

    @Operation(summary = "确认入库单", description = "确认入库单，增加库存数量")
    @PostMapping("/{id}/confirm")
    public R<Void> confirm(@Parameter(description = "入库单ID", required = true) @PathVariable Long id) {
        inboundOrderAppService.confirmInboundOrder(id);
        return R.ok();
    }

    @Operation(summary = "取消入库单", description = "取消入库单，回滚相关数据")
    @PostMapping("/{id}/cancel")
    public R<Void> cancel(@Parameter(description = "入库单ID", required = true) @PathVariable Long id) {
        inboundOrderAppService.cancelInboundOrder(id);
        return R.ok();
    }

    /**
     * 分页查询入库单
     * <p>
     * 支持按入库单号、采购订单ID、仓库ID、状态、日期范围组合条件查询
     * </p>
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 入库单分页结果
     */
    @Operation(summary = "分页查询入库单", description = "支持按入库单号、采购订单ID、仓库ID、状态、日期范围组合条件查询")
    @PostMapping("/page")
    public R<PageResult<InboundOrderItemDTO>> pageQuery(@Valid @RequestBody InboundOrderPageQueryReqDTO queryReqDTO) {
        return R.ok(inboundOrderAppService.pageQuery(queryReqDTO));
    }
}
