package com.erp.finance.interfaces.controller;

import com.erp.common.result.PageResult;
import com.erp.common.result.R;
import com.erp.finance.application.assembler.AccountsReceivableAssembler;
import com.erp.finance.application.service.AccountsReceivableAppService;
import com.erp.finance.domain.dto.AccountsReceivableDTO;
import com.erp.finance.domain.dto.CollectionRecordDTO;
import com.erp.finance.domain.dto.req.AccountsReceivablePageQueryReqDTO;
import com.erp.finance.domain.dto.req.CollectionRecordPageQueryReqDTO;
import com.erp.finance.domain.dto.resp.AccountsReceivableItemDTO;
import com.erp.finance.domain.dto.resp.AccountsReceivableStatisticsDTO;
import com.erp.finance.domain.dto.resp.CollectionRecordItemDTO;
import com.erp.finance.domain.entity.AccountsReceivable;
import com.erp.finance.domain.entity.CollectionRecord;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 应收账款控制器
 * <p>提供应收账款的生成、收款确认、查询等RESTful API接口</p>
 *
 * @author ERP System
 * @since 1.0
 */
@Tag(name = "应收账款管理", description = "应收账款的生成、收款确认、多维度查询等财务管理接口")
@RestController
@RequestMapping("/accounts-receivable")
@RequiredArgsConstructor
public class AccountsReceivableController {

    private final AccountsReceivableAppService accountsReceivableAppService;

    private final AccountsReceivableAssembler accountsReceivableAssembler = AccountsReceivableAssembler.INSTANCE;

    /**
     * 生成应收账款
     *
     * @param saleOrderId 销售订单ID
     * @return 应收账款DTO
     */
    @Operation(summary = "生成应收账款", description = "根据销售订单ID自动生成应收账款记录")
    @PostMapping("/generate")
    public R<AccountsReceivableDTO> generateAccountsReceivable(
            @Parameter(description = "销售订单ID", required = true) @RequestParam("saleOrderId") Long saleOrderId) {
        AccountsReceivable accountsReceivable = accountsReceivableAppService.generateAccountsReceivable(saleOrderId);
        return R.ok(accountsReceivableAssembler.toDTO(accountsReceivable));
    }

    /**
     * 确认收款
     *
     * @param accountsReceivableId 应收账款ID
     * @param collectionRecordDTO  收款记录DTO
     * @return 应收账款DTO
     */
    @Operation(summary = "确认收款", description = "对应收账款进行收款确认，记录收款信息")
    @PostMapping("/confirm-collection")
    public R<AccountsReceivableDTO> confirmCollection(
            @Parameter(description = "应收账款ID", required = true) @RequestParam("accountsReceivableId") Long accountsReceivableId,
            @Valid @RequestBody CollectionRecordDTO collectionRecordDTO) {
        CollectionRecord collectionRecord = accountsReceivableAssembler.toEntity(new AccountsReceivableDTO() {{
            setCollectionRecords(List.of(collectionRecordDTO));
        }}).getCollectionRecords().get(0);
        AccountsReceivable accountsReceivable = accountsReceivableAppService.confirmCollection(accountsReceivableId, collectionRecord);
        return R.ok(accountsReceivableAssembler.toDTO(accountsReceivable));
    }

    /**
     * 查询应收账款
     *
     * @param id 应收账款ID
     * @return 应收账款DTO
     */
    @Operation(summary = "查询应收账款详情", description = "根据应收账款ID查询详细信息")
    @GetMapping("/{id}")
    public R<AccountsReceivableDTO> getAccountsReceivable(@Parameter(description = "应收账款ID", required = true) @PathVariable Long id) {
        AccountsReceivable accountsReceivable = accountsReceivableAppService.getAccountsReceivable(id);
        return R.ok(accountsReceivableAssembler.toDTO(accountsReceivable));
    }

    /**
     * 根据销售订单ID查询应收账款
     *
     * @param saleOrderId 销售订单ID
     * @return 应收账款DTO
     */
    @Operation(summary = "根据销售订单查询应收账款", description = "根据销售订单ID查询对应的应收账款记录")
    @GetMapping("/by-sale-order/{saleOrderId}")
    public R<AccountsReceivableDTO> getAccountsReceivableBySaleOrderId(
            @Parameter(description = "销售订单ID", required = true) @PathVariable Long saleOrderId) {
        AccountsReceivable accountsReceivable = accountsReceivableAppService.getAccountsReceivableBySaleOrderId(saleOrderId);
        return R.ok(accountsReceivableAssembler.toDTO(accountsReceivable));
    }

    /**
     * 根据客户ID查询应收账款
     *
     * @param customerId 客户ID
     * @return 应收账款DTO列表
     */
    @Operation(summary = "根据客户查询应收账款", description = "根据客户ID查询该客户的所有应收账款记录")
    @GetMapping("/by-customer/{customerId}")
    public R<List<AccountsReceivableDTO>> getAccountsReceivableByCustomerId(
            @Parameter(description = "客户ID", required = true) @PathVariable Long customerId) {
        List<AccountsReceivable> accountsReceivables = accountsReceivableAppService.getAccountsReceivableByCustomerId(customerId);
        List<AccountsReceivableDTO> accountsReceivableDTOs = accountsReceivables.stream()
                .map(accountsReceivableAssembler::toDTO)
                .collect(Collectors.toList());
        return R.ok(accountsReceivableDTOs);
    }

    /**
     * 查询所有应收账款
     *
     * @return 应收账款DTO列表
     */
    @Operation(summary = "查询所有应收账款", description = "查询系统中的所有应收账款记录")
    @GetMapping("/all")
    public R<List<AccountsReceivableDTO>> getAllAccountsReceivable() {
        List<AccountsReceivable> accountsReceivables = accountsReceivableAppService.getAllAccountsReceivable();
        List<AccountsReceivableDTO> accountsReceivableDTOs = accountsReceivables.stream()
                .map(accountsReceivableAssembler::toDTO)
                .collect(Collectors.toList());
        return R.ok(accountsReceivableDTOs);
    }

    /**
     * 分页查询应收账款
     * <p>
     * 支持按应收账款编号（模糊查询）、客户ID、销售订单ID、状态组合条件查询
     * </p>
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 应收账款分页结果
     */
    @Operation(summary = "分页查询应收账款", description = "支持按应收账款编号（模糊）、客户ID、销售订单ID、状态组合条件查询")
    @PostMapping("/page")
    public R<PageResult<AccountsReceivableItemDTO>> pageQuery(@Valid @RequestBody AccountsReceivablePageQueryReqDTO queryReqDTO) {
        return R.ok(accountsReceivableAppService.pageQuery(queryReqDTO));
    }

    /**
     * 分页查询收款记录
     * <p>
     * 支持按收款单号（模糊查询）、客户ID、收款方式、收款日期组合条件查询
     * </p>
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 收款记录分页结果
     */
    @Operation(summary = "分页查询收款记录", description = "支持按收款单号（模糊）、客户ID、收款方式、收款日期组合条件查询")
    @PostMapping("/collection-record/page")
    public R<PageResult<CollectionRecordItemDTO>> pageQueryCollectionRecords(@Valid @RequestBody CollectionRecordPageQueryReqDTO queryReqDTO) {
        return R.ok(accountsReceivableAppService.pageQueryCollectionRecords(queryReqDTO));
    }

    /**
     * 获取应收账款统计数据
     * <p>
     * 统计应收总额、本月新增应收总额、已收总额、本月收款总额、未收总额、未收占比、逾期总额
     * </p>
     *
     * @return 应收账款统计数据
     */
    @Operation(summary = "获取应收账款统计数据", description = "统计应收总额、本月新增、已收总额、本月收款、未收总额、未收占比、逾期总额共7个字段")
    @GetMapping("/statistics")
    public R<AccountsReceivableStatisticsDTO> getStatistics() {
        return R.ok(accountsReceivableAppService.getStatistics());
    }
}