package com.erp.finance.application.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.common.exception.BusinessException;
import com.erp.common.result.PageResult;
import com.erp.common.tenant.TenantContextHolder;
import com.erp.finance.application.dto.req.AccountsReceivablePageQueryReqDTO;
import com.erp.finance.application.dto.resp.AccountsReceivableItemDTO;
import com.erp.finance.domain.entity.AccountsReceivable;
import com.erp.finance.domain.entity.CollectionRecord;
import com.erp.finance.domain.repository.AccountsReceivableRepository;
import com.erp.finance.domain.service.AccountsReceivableCalculationService;
import com.erp.finance.exception.FinanceErrorCodeEnum;
import com.erp.finance.infrastructure.convert.AccountsReceivablePageConvert;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 应收账款应用服务
 * <p>提供应收账款的生成、收款确认、查询等业务操作</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AccountsReceivableAppService {

    private final AccountsReceivableRepository accountsReceivableRepository;
    private final AccountsReceivableCalculationService accountsReceivableCalculationService;

    /**
     * 生成应收账款
     *
     * @param saleOrderId 销售订单ID
     * @return 应收账款
     */
    @Transactional(rollbackFor = Exception.class)
    public AccountsReceivable generateAccountsReceivable(Long saleOrderId) {
        Long tenantId = TenantContextHolder.getTenantId();

        // 幂等性检查：先查询是否已存在
        AccountsReceivable existing = accountsReceivableRepository.findBySaleOrderId(saleOrderId, tenantId);
        if (existing != null) {
            log.warn("应收账款已存在，跳过重复创建: saleOrderId={}, receivableId={}", saleOrderId, existing.getId());
            return existing;
        }

        try {
            AccountsReceivable accountsReceivable = accountsReceivableCalculationService.generateAccountsReceivable(saleOrderId, tenantId);
            accountsReceivableCalculationService.calculateReceivableAmountAndDueDate(accountsReceivable);
            accountsReceivable.setTenantId(tenantId);
            return accountsReceivableRepository.save(accountsReceivable);
        } catch (org.springframework.dao.DuplicateKeyException e) {
            // 数据库唯一约束冲突，说明并发场景下已被其他线程创建
            log.warn("应收账款创建时发生唯一键冲突（并发场景），重新查询: saleOrderId={}", saleOrderId);
            AccountsReceivable retryResult = accountsReceivableRepository.findBySaleOrderId(saleOrderId, tenantId);
            if (retryResult == null) {
                log.error("唯一键冲突后未查询到应收账款，可能存在数据异常: saleOrderId={}", saleOrderId);
                throw new BusinessException(FinanceErrorCodeEnum.ACCOUNTS_RECEIVABLE_NOT_FOUND);
            }
            return retryResult;
        }
    }

    /**
     * 确认收款
     *
     * @param accountsReceivableId 应收账款ID
     * @param collectionRecord     收款记录
     * @return 应收账款
     */
    @Transactional(rollbackFor = Exception.class)
    public AccountsReceivable confirmCollection(Long accountsReceivableId, CollectionRecord collectionRecord) {
        AccountsReceivable accountsReceivable = accountsReceivableRepository.findById(accountsReceivableId);
        if (accountsReceivable == null) {
            throw new BusinessException(FinanceErrorCodeEnum.ACCOUNTS_RECEIVABLE_NOT_FOUND);
        }

        collectionRecord.setAccountsReceivableId(accountsReceivableId);
        collectionRecord.setTenantId(TenantContextHolder.getTenantId());
        accountsReceivable.addCollectionRecord(collectionRecord);

        accountsReceivableCalculationService.updateReceivableStatus(accountsReceivable);
        return accountsReceivableRepository.update(accountsReceivable);
    }

    /**
     * 查询应收账款
     *
     * @param id 应收账款ID
     * @return 应收账款
     */
    public AccountsReceivable getAccountsReceivable(Long id) {
        return accountsReceivableRepository.findById(id);
    }

    /**
     * 根据销售订单ID查询应收账款
     *
     * @param saleOrderId 销售订单ID
     * @return 应收账款
     */
    public AccountsReceivable getAccountsReceivableBySaleOrderId(Long saleOrderId) {
        Long tenantId = TenantContextHolder.getTenantId();
        return accountsReceivableRepository.findBySaleOrderId(saleOrderId, tenantId);
    }

    /**
     * 根据客户ID查询应收账款
     *
     * @param customerId 客户ID
     * @return 应收账款列表
     */
    public List<AccountsReceivable> getAccountsReceivableByCustomerId(Long customerId) {
        Long tenantId = TenantContextHolder.getTenantId();
        return accountsReceivableRepository.findByCustomerId(customerId, tenantId);
    }

    /**
     * 查询所有应收账款
     *
     * @return 应收账款列表
     */
    public List<AccountsReceivable> getAllAccountsReceivable() {
        Long tenantId = TenantContextHolder.getTenantId();
        return accountsReceivableRepository.findByTenantId(tenantId);
    }

    /**
     * 分页查询应收账款
     * <p>支持按应收账款编号（模糊）、客户ID、销售订单ID、状态进行组合查询</p>
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 应收账款分页结果
     */
    @Transactional(readOnly = true)
    public PageResult<AccountsReceivableItemDTO> pageQuery(AccountsReceivablePageQueryReqDTO queryReqDTO) {
        // 调用仓储层进行分页查询
        IPage<AccountsReceivable> accountsReceivablePage = accountsReceivableRepository.pageQuery(queryReqDTO);

        // 使用MapStruct转换应收账款列表
        List<AccountsReceivableItemDTO> itemList = AccountsReceivablePageConvert.INSTANCE.toItemListDTO(accountsReceivablePage.getRecords());

        return PageResult.of(
                accountsReceivablePage.getTotal(),
                accountsReceivablePage.getPages(),
                (int) accountsReceivablePage.getCurrent(),
                (int) accountsReceivablePage.getSize(),
                itemList
        );
    }
}