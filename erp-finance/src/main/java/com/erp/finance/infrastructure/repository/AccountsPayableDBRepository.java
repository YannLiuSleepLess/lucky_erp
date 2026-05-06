package com.erp.finance.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.common.tenant.TenantContextHolder;
import com.erp.finance.domain.dto.req.AccountsPayablePageQueryReqDTO;
import com.erp.finance.domain.entity.AccountsPayable;
import com.erp.finance.domain.entity.PaymentRecord;
import com.erp.finance.domain.entity.valueObject.AccountsPayableStatistics;
import com.erp.finance.domain.repository.AccountsPayableRepository;
import com.erp.finance.infrastructure.convert.AccountsPayablePoConvert;
import com.erp.finance.infrastructure.convert.AccountsPayableStatisticsPoConvert;
import com.erp.finance.infrastructure.convert.PaymentRecordPoConvert;
import com.erp.finance.infrastructure.mapper.AccountsPayableMapper;
import com.erp.finance.infrastructure.mapper.PaymentRecordMapper;
import com.erp.finance.infrastructure.po.AccountsPayablePO;
import com.erp.finance.infrastructure.po.AccountsPayableStatisticsPO;
import com.erp.finance.infrastructure.po.PaymentRecordPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 应付账款仓储实现
 * <p>基于MyBatis-Plus实现应付账款数据的持久化操作</p>
 */
@Repository
@RequiredArgsConstructor
public class AccountsPayableDBRepository implements AccountsPayableRepository {

    private final AccountsPayableMapper accountsPayableMapper;
    private final PaymentRecordMapper paymentRecordMapper;

    @Override
    public AccountsPayable save(AccountsPayable accountsPayable) {
        AccountsPayablePO po = AccountsPayablePoConvert.INSTANCE.toPO(accountsPayable);
        po.setTenantId(TenantContextHolder.getTenantId());
        accountsPayableMapper.insert(po);
        accountsPayable.setId(po.getId());

        if (accountsPayable.getPaymentRecords() != null) {
            for (PaymentRecord record : accountsPayable.getPaymentRecords()) {
                PaymentRecordPO recordPO = PaymentRecordPoConvert.INSTANCE.toPO(record);
                recordPO.setAccountsPayableId(po.getId());
                recordPO.setTenantId(TenantContextHolder.getTenantId());
                paymentRecordMapper.insert(recordPO);
                record.setId(recordPO.getId());
            }
        }

        return accountsPayable;
    }

    @Override
    public AccountsPayable update(AccountsPayable accountsPayable) {
        AccountsPayablePO po = AccountsPayablePoConvert.INSTANCE.toPO(accountsPayable);
        accountsPayableMapper.updateById(po);

        if (accountsPayable.getPaymentRecords() != null) {
            for (PaymentRecord record : accountsPayable.getPaymentRecords()) {
                if (record.getId() == null) {
                    PaymentRecordPO recordPO = PaymentRecordPoConvert.INSTANCE.toPO(record);
                    recordPO.setAccountsPayableId(accountsPayable.getId());
                    recordPO.setTenantId(TenantContextHolder.getTenantId());
                    paymentRecordMapper.insert(recordPO);
                    record.setId(recordPO.getId());
                } else {
                    PaymentRecordPO recordPO = PaymentRecordPoConvert.INSTANCE.toPO(record);
                    recordPO.setAccountsPayableId(accountsPayable.getId());
                    paymentRecordMapper.updateById(recordPO);
                }
            }
        }

        return accountsPayable;
    }

    @Override
    public AccountsPayable findById(Long id) {
        AccountsPayablePO po = accountsPayableMapper.selectById(id);
        if (po == null) {
            return null;
        }

        AccountsPayable accountsPayable = AccountsPayablePoConvert.INSTANCE.toEntity(po);
        List<PaymentRecordPO> recordPOs = paymentRecordMapper.selectList(
                new LambdaQueryWrapper<PaymentRecordPO>()
                        .eq(PaymentRecordPO::getAccountsPayableId, id)
        );

        if (recordPOs != null) {
            List<PaymentRecord> records = recordPOs.stream()
                    .map(PaymentRecordPoConvert.INSTANCE::toEntity)
                    .collect(Collectors.toList());
            accountsPayable.setPaymentRecords(records);
        }

        return accountsPayable;
    }

    @Override
    public AccountsPayable findByPurchaseOrderId(Long purchaseOrderId, Long tenantId) {
        AccountsPayablePO po = accountsPayableMapper.selectOne(
                new LambdaQueryWrapper<AccountsPayablePO>()
                        .eq(AccountsPayablePO::getPurchaseOrderId, purchaseOrderId)
                        .eq(AccountsPayablePO::getTenantId, tenantId)
        );

        if (po == null) {
            return null;
        }

        return AccountsPayablePoConvert.INSTANCE.toEntity(po);
    }

    @Override
    public List<AccountsPayable> findBySupplierId(Long supplierId, Long tenantId) {
        List<AccountsPayablePO> pos = accountsPayableMapper.selectList(
                new LambdaQueryWrapper<AccountsPayablePO>()
                        .eq(AccountsPayablePO::getSupplierId, supplierId)
                        .eq(AccountsPayablePO::getTenantId, tenantId)
        );

        return pos.stream()
                .map(AccountsPayablePoConvert.INSTANCE::toEntity)
                .collect(Collectors.toList());
    }

    @Override
    public List<AccountsPayable> findByDueDate(Date dueDate, Long tenantId) {
        List<AccountsPayablePO> pos = accountsPayableMapper.selectList(
                new LambdaQueryWrapper<AccountsPayablePO>()
                        .eq(AccountsPayablePO::getDueDate, dueDate)
                        .eq(AccountsPayablePO::getTenantId, tenantId)
        );

        return pos.stream()
                .map(AccountsPayablePoConvert.INSTANCE::toEntity)
                .collect(Collectors.toList());
    }

    @Override
    public List<AccountsPayable> findByTenantId(Long tenantId) {
        List<AccountsPayablePO> pos = accountsPayableMapper.selectList(
                new LambdaQueryWrapper<AccountsPayablePO>()
                        .eq(AccountsPayablePO::getTenantId, tenantId)
        );

        return pos.stream()
                .map(AccountsPayablePoConvert.INSTANCE::toEntity)
                .collect(Collectors.toList());
    }

    @Override
    public IPage<AccountsPayable> pageQuery(AccountsPayablePageQueryReqDTO queryReqDTO) {
        // 创建分页对象
        Page<AccountsPayablePO> page = new Page<>(queryReqDTO.getPageNum(), queryReqDTO.getPageSize());

        // 构建查询条件
        LambdaQueryWrapper<AccountsPayablePO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AccountsPayablePO::getTenantId, TenantContextHolder.getTenantId());

        // 应付账款编号模糊查询
        if (StringUtils.hasText(queryReqDTO.getPayableNo())) {
            wrapper.like(AccountsPayablePO::getPayableNo, queryReqDTO.getPayableNo());
        }

        // 供应商ID精确匹配
        if (queryReqDTO.getSupplierId() != null) {
            wrapper.eq(AccountsPayablePO::getSupplierId, queryReqDTO.getSupplierId());
        }

        // 采购订单ID精确匹配
        if (queryReqDTO.getPurchaseOrderId() != null) {
            wrapper.eq(AccountsPayablePO::getPurchaseOrderId, queryReqDTO.getPurchaseOrderId());
        }

        // 状态精确匹配
        if (queryReqDTO.getStatus() != null) {
            wrapper.eq(AccountsPayablePO::getStatus, queryReqDTO.getStatus());
        }

        // 应用排序
        applySorting(wrapper, queryReqDTO.getOrderBy(), queryReqDTO.getOrderDirection());

        // 执行分页查询
        IPage<AccountsPayablePO> poPage = accountsPayableMapper.selectPage(page, wrapper);

        // 转换为领域实体分页对象
        Page<AccountsPayable> accountsPayablePage = new Page<>(poPage.getCurrent(), poPage.getSize(), poPage.getTotal());
        List<AccountsPayable> accountsPayableList = poPage.getRecords().stream()
                .map(AccountsPayablePoConvert.INSTANCE::toEntity)
                .collect(Collectors.toList());
        accountsPayablePage.setRecords(accountsPayableList);

        return accountsPayablePage;
    }

    @Override
    public List<AccountsPayable> findByIds(List<Long> ids, Long tenantId) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }

        List<AccountsPayablePO> pos = accountsPayableMapper.selectList(
                new LambdaQueryWrapper<AccountsPayablePO>()
                        .in(AccountsPayablePO::getId, ids)
                        .eq(AccountsPayablePO::getTenantId, tenantId)
        );

        return pos.stream()
                .map(AccountsPayablePoConvert.INSTANCE::toEntity)
                .collect(Collectors.toList());
    }

    /**
     * 应用排序条件
     *
     * @param wrapper        查询包装器
     * @param orderBy        排序字段
     * @param orderDirection 排序方向
     */
    private void applySorting(LambdaQueryWrapper<AccountsPayablePO> wrapper, String orderBy, String orderDirection) {
        // 默认按创建时间倒序
        if (!StringUtils.hasText(orderBy)) {
            orderBy = "createTime";
        }
        if (!StringUtils.hasText(orderDirection)) {
            orderDirection = "DESC";
        }

        // 根据排序字段应用排序
        boolean isAsc = "ASC".equalsIgnoreCase(orderDirection);
        switch (orderBy) {
            case "createTime":
                if (isAsc) {
                    wrapper.orderByAsc(AccountsPayablePO::getCreateTime);
                } else {
                    wrapper.orderByDesc(AccountsPayablePO::getCreateTime);
                }
                break;
            case "updateTime":
                if (isAsc) {
                    wrapper.orderByAsc(AccountsPayablePO::getUpdateTime);
                } else {
                    wrapper.orderByDesc(AccountsPayablePO::getUpdateTime);
                }
                break;
            case "payableAmount":
                if (isAsc) {
                    wrapper.orderByAsc(AccountsPayablePO::getPayableAmount);
                } else {
                    wrapper.orderByDesc(AccountsPayablePO::getPayableAmount);
                }
                break;
            case "dueDate":
                if (isAsc) {
                    wrapper.orderByAsc(AccountsPayablePO::getDueDate);
                } else {
                    wrapper.orderByDesc(AccountsPayablePO::getDueDate);
                }
                break;
            default:
                // 默认按创建时间倒序
                wrapper.orderByDesc(AccountsPayablePO::getCreateTime);
                break;
        }
    }

    @Override
    public AccountsPayableStatistics getStatistics(Long tenantId, Date startDate, Date endDate, Date currentDate) {
        // 1. 调用Mapper执行SQL聚合查询
        AccountsPayableStatisticsPO statisticsPO = accountsPayableMapper.getStatistics(tenantId, startDate, endDate, currentDate);

        // 2. 处理null情况，返回默认值对象
        if (statisticsPO == null) {
            statisticsPO = new AccountsPayableStatisticsPO();
            statisticsPO.setTotalPayableAmount(BigDecimal.ZERO);
            statisticsPO.setMonthlyNewPayableAmount(BigDecimal.ZERO);
            statisticsPO.setTotalPaidAmount(BigDecimal.ZERO);
            statisticsPO.setTotalUnpaidAmount(BigDecimal.ZERO);
            statisticsPO.setOverdueAmount(BigDecimal.ZERO);
        }

        // 3. 使用MapStruct转换为领域层值对象
        return AccountsPayableStatisticsPoConvert.INSTANCE.toValueObject(statisticsPO);
    }

}