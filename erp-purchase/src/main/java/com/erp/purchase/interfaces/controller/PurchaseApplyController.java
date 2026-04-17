package com.erp.purchase.interfaces.controller;

import com.erp.common.result.PageResult;
import com.erp.common.result.R;
import com.erp.purchase.application.dto.PurchaseApplyCreateReqDTO;
import com.erp.purchase.application.dto.PurchaseApplyItemDTO;
import com.erp.purchase.application.dto.PurchaseApplyRespDTO;
import com.erp.purchase.application.dto.PurchaseApplyUpdateReqDTO;
import com.erp.purchase.application.dto.req.PurchaseApplyPageQueryReqDTO;
import com.erp.purchase.application.service.PurchaseApplyAppService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 采购申请控制器
 * <p>提供采购申请的RESTful API接口，包括创建、更新、删除、查询、审核和拒绝等操作</p>
 *
 * @author ERP Team
 */
@Tag(name = "采购申请管理", description = "采购申请的创建、审核、拒绝等流程管理接口")
@RestController
@RequestMapping("/apply")
public class PurchaseApplyController {

    private final PurchaseApplyAppService purchaseApplyAppService;

    /**
     * 构造方法注入
     *
     * @param purchaseApplyAppService 采购申请应用服务
     */
    public PurchaseApplyController(PurchaseApplyAppService purchaseApplyAppService) {
        this.purchaseApplyAppService = purchaseApplyAppService;
    }

    /**
     * 创建采购申请
     *
     * @param reqDTO 采购申请创建请求DTO
     * @return 操作结果
     */
    @Operation(summary = "创建采购申请", description = "提交新的采购申请，包含物料、数量、期望日期等信息")
    @PostMapping
    public R<Void> create(@Valid @RequestBody PurchaseApplyCreateReqDTO reqDTO) {
        purchaseApplyAppService.createPurchaseApply(reqDTO);
        return R.ok();
    }

    /**
     * 更新采购申请
     *
     * @param reqDTO 采购申请更新请求DTO
     * @return 操作结果
     */
    @Operation(summary = "更新采购申请", description = "修改未审核的采购申请信息，不允许修改单号、日期、审核状态")
    @PutMapping
    public R<Void> update(@Valid @RequestBody PurchaseApplyUpdateReqDTO reqDTO) {
        purchaseApplyAppService.updatePurchaseApply(reqDTO);
        return R.ok();
    }

    /**
     * 删除采购申请
     *
     * @param id 采购申请ID
     * @return 操作结果
     */
    @Operation(summary = "删除采购申请", description = "根据采购申请ID逻辑删除采购申请")
    @DeleteMapping("/{id}")
    public R<Void> delete(@Parameter(description = "采购申请ID", required = true) @PathVariable Long id) {
        purchaseApplyAppService.deletePurchaseApply(id);
        return R.ok();
    }

    /**
     * 根据ID查询采购申请
     *
     * @param id 采购申请ID
     * @return 采购申请响应DTO
     */
    @Operation(summary = "查询采购申请详情", description = "根据采购申请ID查询详细信息")
    @GetMapping("/{id}")
    public R<PurchaseApplyRespDTO> getById(@Parameter(description = "采购申请ID", required = true) @PathVariable Long id) {
        PurchaseApplyRespDTO respDTO = purchaseApplyAppService.getPurchaseApplyById(id);
        return R.ok(respDTO);
    }

    /**
     * 查询所有采购申请列表
     *
     * @return 采购申请响应DTO列表
     */
    @Operation(summary = "查询所有采购申请", description = "查询系统中的所有采购申请列表")
    @GetMapping
    public R<List<PurchaseApplyRespDTO>> list() {
        List<PurchaseApplyRespDTO> list = purchaseApplyAppService.getPurchaseApplyList();
        return R.ok(list);
    }

    /**
     * 根据申请人查询采购申请列表
     *
     * @param applicant 申请人
     * @return 采购申请响应DTO列表
     */
    @Operation(summary = "根据申请人查询采购申请", description = "根据申请人姓名查询其提交的所有采购申请")
    @GetMapping("/applicant/{applicant}")
    public R<List<PurchaseApplyRespDTO>> getByApplicant(
            @Parameter(description = "申请人姓名", required = true) @PathVariable String applicant) {
        List<PurchaseApplyRespDTO> list = purchaseApplyAppService.getPurchaseAppliesByApplicant(applicant);
        return R.ok(list);
    }

    /**
     * 根据审核状态查询采购申请列表
     *
     * @param auditStatus 审核状态
     * @return 采购申请响应DTO列表
     */
    @Operation(summary = "根据审核状态查询采购申请", description = "根据审核状态（0-待审核，1-已通过，2-已拒绝）查询采购申请列表")
    @GetMapping("/audit-status/{auditStatus}")
    public R<List<PurchaseApplyRespDTO>> getByAuditStatus(
            @Parameter(description = "审核状态：0-待审核，1-已通过，2-已拒绝", required = true) @PathVariable Integer auditStatus) {
        List<PurchaseApplyRespDTO> list = purchaseApplyAppService.getPurchaseAppliesByAuditStatus(auditStatus);
        return R.ok(list);
    }

    /**
     * 审核采购申请
     *
     * @param id 采购申请ID
     * @return 操作结果
     */
    @Operation(summary = "审核采购申请", description = "将采购申请状态设置为审核通过")
    @PutMapping("/{id}/audit")
    public R<Void> audit(@Parameter(description = "采购申请ID", required = true) @PathVariable Long id) {
        purchaseApplyAppService.auditPurchaseApply(id);
        return R.ok();
    }

    /**
     * 拒绝采购申请
     *
     * @param id 采购申请ID
     * @return 操作结果
     */
    @Operation(summary = "拒绝采购申请", description = "将采购申请状态设置为审核拒绝")
    @PutMapping("/{id}/reject")
    public R<Void> reject(@Parameter(description = "采购申请ID", required = true) @PathVariable Long id) {
        purchaseApplyAppService.rejectPurchaseApply(id);
        return R.ok();
    }

    /**
     * 分页查询采购申请
     * 支持按申请单号（模糊）、申请人（模糊）、审核状态进行组合查询
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 采购申请分页结果
     */
    @Operation(summary = "分页查询采购申请", description = "支持按申请单号（模糊）、申请人（模糊）、审核状态进行组合查询")
    @PostMapping("/page")
    public R<PageResult<PurchaseApplyItemDTO>> pageQuery(@Valid @RequestBody PurchaseApplyPageQueryReqDTO queryReqDTO) {
        return R.ok(purchaseApplyAppService.pageQuery(queryReqDTO));
    }
}
