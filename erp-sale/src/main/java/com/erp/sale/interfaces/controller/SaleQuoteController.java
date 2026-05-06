package com.erp.sale.interfaces.controller;

import com.erp.common.result.PageResult;
import com.erp.common.result.R;
import com.erp.sale.application.service.SaleQuoteAppService;
import com.erp.sale.domain.dto.req.SaleQuotePageQueryReqDTO;
import com.erp.sale.domain.dto.req.SaleQuoteReqDTO;
import com.erp.sale.domain.dto.resp.SaleQuoteItemDTO;
import com.erp.sale.domain.dto.resp.SaleQuoteRespDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 销售报价控制器
 * <p>提供销售报价的RESTful API接口，包括创建、查询、更新、删除和转订单等功能</p>
 *
 * @author ERP Team
 */
@Tag(name = "销售报价管理", description = "销售报价单的创建、查询、更新、转订单等管理接口")
@RestController
@RequestMapping("/quote")
@RequiredArgsConstructor
public class SaleQuoteController {
    private final SaleQuoteAppService saleQuoteAppService;

    /**
     * 创建销售报价单
     *
     * @param reqDTO 销售报价请求DTO
     * @return 统一响应结果，包含销售报价响应DTO
     */
    @Operation(summary = "创建销售报价单", description = "为客户创建销售报价单，包含物料、价格、有效期等信息")
    @PostMapping
    public R<SaleQuoteRespDTO> createQuote(@Valid @RequestBody SaleQuoteReqDTO reqDTO) {
        SaleQuoteRespDTO respDTO = saleQuoteAppService.createQuote(reqDTO);
        return R.ok(respDTO);
    }

    /**
     * 根据ID查询销售报价单
     *
     * @param id 报价单ID
     * @return 统一响应结果，包含销售报价响应DTO
     */
    @Operation(summary = "查询报价单详情", description = "根据报价单ID查询详细信息")
    @GetMapping("/{id}")
    public R<SaleQuoteRespDTO> getQuoteById(@Parameter(description = "报价单ID", required = true) @PathVariable Long id) {
        SaleQuoteRespDTO respDTO = saleQuoteAppService.getQuoteById(id);
        return R.ok(respDTO);
    }

    /**
     * 根据客户ID查询销售报价单列表
     *
     * @param customerId 客户ID
     * @return 统一响应结果，包含销售报价响应DTO列表
     */
    @Operation(summary = "根据客户查询报价单", description = "根据客户ID查询该客户的所有报价单")
    @GetMapping("/customer/{customerId}")
    public R<List<SaleQuoteRespDTO>> getQuotesByCustomerId(
            @Parameter(description = "客户ID", required = true) @PathVariable Long customerId) {
        List<SaleQuoteRespDTO> respDTOs = saleQuoteAppService.getQuotesByCustomerId(customerId);
        return R.ok(respDTOs);
    }

    /**
     * 更新销售报价单
     *
     * @param reqDTO 销售报价请求DTO
     * @return 统一响应结果，包含销售报价响应DTO
     */
    @Operation(summary = "更新销售报价单", description = "修改报价单信息，如价格、有效期等")
    @PutMapping
    public R<SaleQuoteRespDTO> updateQuote(@Valid @RequestBody SaleQuoteReqDTO reqDTO) {
        SaleQuoteRespDTO respDTO = saleQuoteAppService.updateQuote(reqDTO);
        return R.ok(respDTO);
    }

    /**
     * 删除销售报价单
     *
     * @param id 报价单ID
     * @return 统一响应结果
     */
    @Operation(summary = "删除销售报价单", description = "根据报价单ID逻辑删除报价单")
    @DeleteMapping("/{id}")
    public R<Void> deleteQuote(@Parameter(description = "报价单ID", required = true) @PathVariable Long id) {
        saleQuoteAppService.deleteQuote(id);
        return R.ok();
    }

    /**
     * 将报价单转换为订单
     *
     * @param id 报价单ID
     * @return 统一响应结果，包含销售报价响应DTO
     */
    @Operation(summary = "报价单转订单", description = "将已确认的报价单转换为正式销售订单")
    @PostMapping("/convert/{id}")
    public R<SaleQuoteRespDTO> convertToOrder(@Parameter(description = "报价单ID", required = true) @PathVariable Long id) {
        SaleQuoteRespDTO respDTO = saleQuoteAppService.convertToOrder(id);
        return R.ok(respDTO);
    }

    /**
     * 分页查询销售报价
     * <p>支持按报价单编号（模糊）、客户ID进行组合查询</p>
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 销售报价分页结果
     */
    @Operation(summary = "分页查询销售报价", description = "支持按报价单编号（模糊）、客户ID进行组合查询")
    @PostMapping("/page")
    public R<PageResult<SaleQuoteItemDTO>> pageQuery(@Valid @RequestBody SaleQuotePageQueryReqDTO queryReqDTO) {
        return R.ok(saleQuoteAppService.pageQuery(queryReqDTO));
    }

    /**
     * 取消销售报价单
     *
     * @param id 报价单ID
     * @return 统一响应结果
     */
    @Operation(summary = "取消销售报价单", description = "将草稿状态的报价单取消")
    @PutMapping("/{id}/cancel")
    public R<Void> cancelQuote(@Parameter(description = "报价单ID", required = true) @PathVariable Long id) {
        saleQuoteAppService.cancelQuote(id);
        return R.ok();
    }
}
