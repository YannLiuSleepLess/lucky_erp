package com.erp.finance.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.common.tenant.TenantContextHolder;
import com.erp.finance.domain.dto.req.AccountsReceivablePageQueryReqDTO;
import com.erp.finance.domain.entity.AccountsReceivable;
import com.erp.finance.domain.entity.CollectionRecord;
import com.erp.finance.domain.entity.valueObject.AccountsReceivableStatistics;
import com.erp.finance.domain.repository.AccountsReceivableRepository;
import com.erp.finance.infrastructure.convert.AccountsReceivablePoConvert;
import com.erp.finance.infrastructure.convert.AccountsReceivableStatisticsPoConvert;
import com.erp.finance.infrastructure.convert.CollectionRecordPoConvert;
import com.erp.finance.infrastructure.mapper.AccountsReceivableMapper;
import com.erp.finance.infrastructure.mapper.CollectionRecordMapper;
import com.erp.finance.infrastructure.po.AccountsReceivablePO;
import com.erp.finance.infrastructure.po.AccountsReceivableStatisticsPO;
import com.erp.finance.infrastructure.po.CollectionRecordPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 应收账款仓储实现
 * <p>基于MyBatis-Plus实现应收账款数据的持久化操作</p>
 */
@Repository
@RequiredArgsConstructor
public class AccountsReceivableDBRepository implements AccountsReceivableRepository {

    private final AccountsReceivableMapper accountsReceivableMapper;
    private final CollectionRecordMapper collectionRecordMapper;

    @Override
    public AccountsReceivable save(AccountsReceivable accountsReceivable) {
        AccountsReceivablePO po = AccountsReceivablePoConvert.INSTANCE.toPO(accountsReceivable);
        po.setTenantId(TenantContextHolder.getTenantId());
        accountsReceivableMapper.insert(po);
        accountsReceivable.setId(po.getId());

        if (accountsReceivable.getCollectionRecords() != null) {
            for (CollectionRecord record : accountsReceivable.getCollectionRecords()) {
                CollectionRecordPO recordPO = CollectionRecordPoConvert.INSTANCE.toPO(record);
                recordPO.setAccountsReceivableId(po.getId());
                recordPO.setTenantId(TenantContextHolder.getTenantId());
                collectionRecordMapper.insert(recordPO);
                record.setId(recordPO.getId());
            }
        }

        return accountsReceivable;
    }

    @Override
    public AccountsReceivable update(AccountsReceivable accountsReceivable) {
        AccountsReceivablePO po = AccountsReceivablePoConvert.INSTANCE.toPO(accountsReceivable);
        accountsReceivableMapper.updateById(po);

        if (accountsReceivable.getCollectionRecords() != null) {
            for (CollectionRecord record : accountsReceivable.getCollectionRecords()) {
                if (record.getId() == null) {
                    CollectionRecordPO recordPO = CollectionRecordPoConvert.INSTANCE.toPO(record);
                    recordPO.setAccountsReceivableId(accountsReceivable.getId());
                    recordPO.setTenantId(TenantContextHolder.getTenantId());
                    collectionRecordMapper.insert(recordPO);
                    record.setId(recordPO.getId());
                } else {
                    CollectionRecordPO recordPO = CollectionRecordPoConvert.INSTANCE.toPO(record);
                    recordPO.setAccountsReceivableId(accountsReceivable.getId());
                    collectionRecordMapper.updateById(recordPO);
                }
            }
        }

        return accountsReceivable;
    }

    @Override
    public AccountsReceivable findById(Long id) {
        AccountsReceivablePO po = accountsReceivableMapper.selectById(id);
        if (po == null) {
            return null;
        }

        AccountsReceivable accountsReceivable = AccountsReceivablePoConvert.INSTANCE.toEntity(po);
        List<CollectionRecordPO> recordPOs = collectionRecordMapper.selectList(
                new LambdaQueryWrapper<CollectionRecordPO>()
                        .eq(CollectionRecordPO::getAccountsReceivableId, id)
        );

        if (recordPOs != null) {
            List<CollectionRecord> records = recordPOs.stream()
                    .map(CollectionRecordPoConvert.INSTANCE::toEntity)
                    .collect(Collectors.toList());
            accountsReceivable.setCollectionRecords(records);
        }

        return accountsReceivable;
    }

    @Override
    public AccountsReceivable findBySaleOrderId(Long saleOrderId, Long tenantId) {
        AccountsReceivablePO po = accountsReceivableMapper.selectOne(
                new LambdaQueryWrapper<AccountsReceivablePO>()
                        .eq(AccountsReceivablePO::getSaleOrderId, saleOrderId)
                        .eq(AccountsReceivablePO::getTenantId, tenantId)
        );

        if (po == null) {
            return null;
        }

        return AccountsReceivablePoConvert.INSTANCE.toEntity(po);
    }

    @Override
    public List<AccountsReceivable> findByCustomerId(Long customerId, Long tenantId) {
        List<AccountsReceivablePO> pos = accountsReceivableMapper.selectList(
                new LambdaQueryWrapper<AccountsReceivablePO>()
                        .eq(AccountsReceivablePO::getCustomerId, customerId)
                        .eq(AccountsReceivablePO::getTenantId, tenantId)
        );

        return pos.stream()
                .map(AccountsReceivablePoConvert.INSTANCE::toEntity)
                .collect(Collectors.toList());
    }

    @Override
    public List<AccountsReceivable> findByDueDate(Date dueDate, Long tenantId) {
        List<AccountsReceivablePO> pos = accountsReceivableMapper.selectList(
                new LambdaQueryWrapper<AccountsReceivablePO>()
                        .eq(AccountsReceivablePO::getDueDate, dueDate)
                        .eq(AccountsReceivablePO::getTenantId, tenantId)
        );

        return pos.stream()
                .map(AccountsReceivablePoConvert.INSTANCE::toEntity)
                .collect(Collectors.toList());
    }

    @Override
    public List<AccountsReceivable> findByTenantId(Long tenantId) {
        List<AccountsReceivablePO> pos = accountsReceivableMapper.selectList(
                new LambdaQueryWrapper<AccountsReceivablePO>()
                        .eq(AccountsReceivablePO::getTenantId, tenantId)
        );

        return pos.stream()
                .map(AccountsReceivablePoConvert.INSTANCE::toEntity)
                .collect(Collectors.toList());
    }

    @Override
    public IPage<AccountsReceivable> pageQuery(AccountsReceivablePageQueryReqDTO queryReqDTO) {
        // 创建分页对象
        Page<AccountsReceivablePO> page = new Page<>(queryReqDTO.getPageNum(), queryReqDTO.getPageSize());

        // 构建查询条件
        LambdaQueryWrapper<AccountsReceivablePO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AccountsReceivablePO::getTenantId, TenantContextHolder.getTenantId());

        // 应收账款编号模糊查询
        if (StringUtils.hasText(queryReqDTO.getReceivableNo())) {
            wrapper.like(AccountsReceivablePO::getReceivableNo, queryReqDTO.getReceivableNo());
        }

        // 客户ID精确匹配
        if (queryReqDTO.getCustomerId() != null) {
            wrapper.eq(AccountsReceivablePO::getCustomerId, queryReqDTO.getCustomerId());
        }

        // 销售订单ID精确匹配
        if (queryReqDTO.getSaleOrderId() != null) {
            wrapper.eq(AccountsReceivablePO::getSaleOrderId, queryReqDTO.getSaleOrderId());
        }

        // 状态精确匹配
        if (queryReqDTO.getStatus() != null) {
            wrapper.eq(AccountsReceivablePO::getStatus, queryReqDTO.getStatus());
        }

        // 应用排序
        applySorting(wrapper, queryReqDTO.getOrderBy(), queryReqDTO.getOrderDirection());

        // 执行分页查询
        IPage<AccountsReceivablePO> poPage = accountsReceivableMapper.selectPage(page, wrapper);

        // 转换为领域实体分页对象
        Page<AccountsReceivable> accountsReceivablePage = new Page<>(poPage.getCurrent(), poPage.getSize(), poPage.getTotal());
        List<AccountsReceivable> accountsReceivableList = poPage.getRecords().stream()
                .map(AccountsReceivablePoConvert.INSTANCE::toEntity)
                .collect(Collectors.toList());
        accountsReceivablePage.setRecords(accountsReceivableList);

        return accountsReceivablePage;
    }

    @Override
    public List<AccountsReceivable> findByIds(List<Long> ids, Long tenantId) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }

        List<AccountsReceivablePO> pos = accountsReceivableMapper.selectList(
                new LambdaQueryWrapper<AccountsReceivablePO>()
                        .in(AccountsReceivablePO::getId, ids)
                        .eq(AccountsReceivablePO::getTenantId, tenantId)
        );

        return pos.stream()
                .map(AccountsReceivablePoConvert.INSTANCE::toEntity)
                .collect(Collectors.toList());
    }

    /**
     * 应用排序条件
     *
     * @param wrapper        查询包装器
     * @param orderBy        排序字段
     * @param orderDirection 排序方向
     */
    private void applySorting(LambdaQueryWrapper<AccountsReceivablePO> wrapper, String orderBy, String orderDirection) {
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
                    wrapper.orderByAsc(AccountsReceivablePO::getCreateTime);
                } else {
                    wrapper.orderByDesc(AccountsReceivablePO::getCreateTime);
                }
                break;
            case "updateTime":
                if (isAsc) {
                    wrapper.orderByAsc(AccountsReceivablePO::getUpdateTime);
                } else {
                    wrapper.orderByDesc(AccountsReceivablePO::getUpdateTime);
                }
                break;
            case "receivableAmount":
                if (isAsc) {
                    wrapper.orderByAsc(AccountsReceivablePO::getReceivableAmount);
                } else {
                    wrapper.orderByDesc(AccountsReceivablePO::getReceivableAmount);
                }
                break;
            case "dueDate":
                if (isAsc) {
                    wrapper.orderByAsc(AccountsReceivablePO::getDueDate);
                } else {
                    wrapper.orderByDesc(AccountsReceivablePO::getDueDate);
                }
                break;
            default:
                // 默认按创建时间倒序
                wrapper.orderByDesc(AccountsReceivablePO::getCreateTime);
                break;
        }
    }

    @Override
    public BigDecimal sumReceivableAmount(Long tenantId) {
        // 已废弃：使用 getStatistics 代替
        throw new UnsupportedOperationException("请使用 getStatistics 方法");
    }

    @Override
    public BigDecimal sumMonthlyNewReceivableAmount(Long tenantId, Date startDate, Date endDate) {
        // 已废弃：使用 getStatistics 代替
        throw new UnsupportedOperationException("请使用 getStatistics 方法");
    }

    @Override
    public BigDecimal sumCollectedAmount(Long tenantId) {
        // 已废弃：使用 getStatistics 代替
        throw new UnsupportedOperationException("请使用 getStatistics 方法");
    }

    @Override
    public BigDecimal sumUncollectedAmount(Long tenantId) {
        // 已废弃：使用 getStatistics 代替
        throw new UnsupportedOperationException("请使用 getStatistics 方法");
    }

    @Override
    public BigDecimal sumOverdueAmount(Long tenantId, Date currentDate) {
        // 已废弃：使用 getStatistics 代替
        throw new UnsupportedOperationException("请使用 getStatistics 方法");
    }

    @Override
    public AccountsReceivableStatistics getStatistics(Long tenantId, Date startDate, Date endDate, Date currentDate) {
        // 1. 调用Mapper执行SQL聚合查询
        AccountsReceivableStatisticsPO statisticsPO = accountsReceivableMapper.getStatistics(tenantId, startDate, endDate, currentDate);

        // 2. 处理null情况，返回默认值对象
        if (statisticsPO == null) {
            statisticsPO = new AccountsReceivableStatisticsPO();
            statisticsPO.setTotalReceivableAmount(BigDecimal.ZERO);
            statisticsPO.setMonthlyNewReceivableAmount(BigDecimal.ZERO);
            statisticsPO.setTotalCollectedAmount(BigDecimal.ZERO);
            statisticsPO.setTotalUncollectedAmount(BigDecimal.ZERO);
            statisticsPO.setOverdueAmount(BigDecimal.ZERO);
        }

        // 3. 使用MapStruct转换为领域层值对象
        return AccountsReceivableStatisticsPoConvert.INSTANCE.toValueObject(statisticsPO);
    }
}