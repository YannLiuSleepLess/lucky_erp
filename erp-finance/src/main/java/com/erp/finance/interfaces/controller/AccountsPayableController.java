package com.erp.finance.interfaces.controller;

import com.erp.common.result.PageResult;
import com.erp.common.result.R;
import com.erp.finance.application.assembler.AccountsPayableAssembler;
import com.erp.finance.application.service.AccountsPayableAppService;
import com.erp.finance.domain.dto.AccountsPayableDTO;
import com.erp.finance.domain.dto.PaymentRecordDTO;
import com.erp.finance.domain.dto.req.AccountsPayablePageQueryReqDTO;
import com.erp.finance.domain.dto.req.PaymentRecordPageQueryReqDTO;
import com.erp.finance.domain.dto.resp.AccountsPayableItemDTO;
import com.erp.finance.domain.dto.resp.AccountsPayableStatisticsDTO;
import com.erp.finance.domain.dto.resp.PaymentRecordItemDTO;
import com.erp.finance.domain.entity.AccountsPayable;
import com.erp.finance.domain.entity.PaymentRecord;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 应付账款控制器
 * <p>提供应付账款的生成、付款确认、查询等RESTful API接口</p>
 *
 * @author ERP System
 * @since 1.0
 */
@Tag(name = "应付账款管理", description = "应付账款的生成、付款确认、多维度查询等财务管理接口")
@RestController
@RequestMapping("/accounts-payable")
@RequiredArgsConstructor
public class AccountsPayableController {

    private final AccountsPayableAppService accountsPayableAppService;

    private final AccountsPayableAssembler accountsPayableAssembler = AccountsPayableAssembler.INSTANCE;

    /**
     * 生成应付账款
     *
     * @param purchaseOrderId 采购订单ID
     * @return 应付账款DTO
     */
    @Operation(summary = "生成应付账款", description = "根据采购订单ID自动生成应付账款记录")
    @PostMapping("/generate")
    public R<AccountsPayableDTO> generateAccountsPayable(
            @Parameter(description = "采购订单ID", required = true) @RequestParam("purchaseOrderId") Long purchaseOrderId) {
        AccountsPayable accountsPayable = accountsPayableAppService.generateAccountsPayable(purchaseOrderId);
        return R.ok(accountsPayableAssembler.toDTO(accountsPayable));
    }

    /**
     * 确认付款
     *
     * @param accountsPayableId 应付账款ID
     * @param paymentRecordDTO  付款记录DTO
     * @return 应付账款DTO
     */
    @Operation(summary = "确认付款", description = "对应付账款进行付款确认，记录付款信息")
    @PostMapping("/confirm-payment")
    public R<AccountsPayableDTO> confirmPayment(
            @Parameter(description = "应付账款ID", required = true) @RequestParam("accountsPayableId") Long accountsPayableId,
            @Valid @RequestBody PaymentRecordDTO paymentRecordDTO) {
        PaymentRecord paymentRecord = accountsPayableAssembler.toEntity(new AccountsPayableDTO() {{
            setPaymentRecords(List.of(paymentRecordDTO));
        }}).getPaymentRecords().get(0);
        AccountsPayable accountsPayable = accountsPayableAppService.confirmPayment(accountsPayableId, paymentRecord);
        return R.ok(accountsPayableAssembler.toDTO(accountsPayable));
    }

    /**
     * 查询应付账款
     *
     * @param id 应付账款ID
     * @return 应付账款DTO
     */
    @Operation(summary = "查询应付账款详情", description = "根据应付账款ID查询详细信息")
    @GetMapping("/{id}")
    public R<AccountsPayableDTO> getAccountsPayable(@Parameter(description = "应付账款ID", required = true) @PathVariable Long id) {
        AccountsPayable accountsPayable = accountsPayableAppService.getAccountsPayable(id);
        return R.ok(accountsPayableAssembler.toDTO(accountsPayable));
    }

    /**
     * 根据采购订单ID查询应付账款
     *
     * @param purchaseOrderId 采购订单ID
     * @return 应付账款DTO
     */
    @Operation(summary = "根据采购订单查询应付账款", description = "根据采购订单ID查询对应的应付账款记录")
    @GetMapping("/by-purchase-order/{purchaseOrderId}")
    public R<AccountsPayableDTO> getAccountsPayableByPurchaseOrderId(
            @Parameter(description = "采购订单ID", required = true) @PathVariable Long purchaseOrderId) {
        AccountsPayable accountsPayable = accountsPayableAppService.getAccountsPayableByPurchaseOrderId(purchaseOrderId);
        return R.ok(accountsPayableAssembler.toDTO(accountsPayable));
    }

    /**
     * 根据供应商ID查询应付账款
     *
     * @param supplierId 供应商ID
     * @return 应付账款DTO列表
     */
    @Operation(summary = "根据供应商查询应付账款", description = "根据供应商ID查询该供应商的所有应付账款记录")
    @GetMapping("/by-supplier/{supplierId}")
    public R<List<AccountsPayableDTO>> getAccountsPayableBySupplierId(
            @Parameter(description = "供应商ID", required = true) @PathVariable Long supplierId) {
        List<AccountsPayable> accountsPayables = accountsPayableAppService.getAccountsPayableBySupplierId(supplierId);
        List<AccountsPayableDTO> accountsPayableDTOs = accountsPayables.stream()
                .map(accountsPayableAssembler::toDTO)
                .collect(Collectors.toList());
        return R.ok(accountsPayableDTOs);
    }

    /**
     * 查询所有应付账款
     *
     * @return 应付账款DTO列表
     */
    @Operation(summary = "查询所有应付账款", description = "查询系统中的所有应付账款记录")
    @GetMapping("/all")
    public R<List<AccountsPayableDTO>> getAllAccountsPayable() {
        List<AccountsPayable> accountsPayables = accountsPayableAppService.getAllAccountsPayable();
        List<AccountsPayableDTO> accountsPayableDTOs = accountsPayables.stream()
                .map(accountsPayableAssembler::toDTO)
                .collect(Collectors.toList());
        return R.ok(accountsPayableDTOs);
    }

    /**
     * 分页查询应付账款
     * <p>
     * 支持按应付账款编号（模糊查询）、供应商ID、采购订单ID、状态组合条件查询
     * </p>
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 应付账款分页结果
     */
    @Operation(summary = "分页查询应付账款", description = "支持按应付账款编号（模糊）、供应商ID、采购订单ID、状态组合条件查询")
    @PostMapping("/page")
    public R<PageResult<AccountsPayableItemDTO>> pageQuery(@Valid @RequestBody AccountsPayablePageQueryReqDTO queryReqDTO) {
        return R.ok(accountsPayableAppService.pageQuery(queryReqDTO));
    }

    /**
     * 分页查询付款记录
     * <p>
     * 支持按付款单号（模糊查询）、供应商ID、付款方式、付款日期组合条件查询
     * </p>
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 付款记录分页结果
     */
    @Operation(summary = "分页查询付款记录", description = "支持按付款单号（模糊）、供应商ID、付款方式、付款日期组合条件查询")
    @PostMapping("/payment-record/page")
    public R<PageResult<PaymentRecordItemDTO>> pageQueryPaymentRecords(@Valid @RequestBody PaymentRecordPageQueryReqDTO queryReqDTO) {
        return R.ok(accountsPayableAppService.pageQueryPaymentRecords(queryReqDTO));
    }

    /**
     * 获取应付账款统计数据
     * <p>
     * 统计应付总额、本月新增应付总额、已付总额、本月付款总额、未付总额、未付占比、逾期总额
     * </p>
     *
     * @return 应付账款统计数据
     */
    @Operation(summary = "获取应付账款统计数据", description = "统计应付总额、本月新增、已付总额、本月付款、未付总额、未付占比、逾期总额共7个字段")
    @GetMapping("/statistics")
    public R<AccountsPayableStatisticsDTO> getStatistics() {
        return R.ok(accountsPayableAppService.getStatistics());
    }
}