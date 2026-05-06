package com.erp.finance.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.common.tenant.TenantContextHolder;
import com.erp.finance.domain.dto.req.CollectionRecordPageQueryReqDTO;
import com.erp.finance.domain.entity.CollectionRecord;
import com.erp.finance.domain.repository.CollectionRecordRepository;
import com.erp.finance.infrastructure.convert.CollectionRecordPoConvert;
import com.erp.finance.infrastructure.mapper.CollectionRecordMapper;
import com.erp.finance.infrastructure.po.CollectionRecordPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 收款记录仓储实现
 * <p>基于MyBatis-Plus实现收款记录数据的持久化操作</p>
 */
@Repository
@RequiredArgsConstructor
public class CollectionRecordDBRepository implements CollectionRecordRepository {

    private final CollectionRecordMapper collectionRecordMapper;

    @Override
    public IPage<CollectionRecord> pageQuery(CollectionRecordPageQueryReqDTO queryReqDTO) {
        // 创建分页对象
        Page<CollectionRecordPO> page = new Page<>(queryReqDTO.getPageNum(), queryReqDTO.getPageSize());

        // 构建查询条件
        LambdaQueryWrapper<CollectionRecordPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CollectionRecordPO::getTenantId, TenantContextHolder.getTenantId());

        // 收款单号模糊查询
        if (StringUtils.hasText(queryReqDTO.getCollectionNo())) {
            wrapper.like(CollectionRecordPO::getCollectionNo, queryReqDTO.getCollectionNo());
        }

        // 收款方式精确匹配
        if (StringUtils.hasText(queryReqDTO.getCollectionMethod())) {
            wrapper.eq(CollectionRecordPO::getCollectionMethod, queryReqDTO.getCollectionMethod());
        }

        // 收款日期范围查询
        if (queryReqDTO.getCollectionDateStart() != null) {
            wrapper.ge(CollectionRecordPO::getCollectionDate, queryReqDTO.getCollectionDateStart());
        }
        if (queryReqDTO.getCollectionDateEnd() != null) {
            wrapper.le(CollectionRecordPO::getCollectionDate, queryReqDTO.getCollectionDateEnd());
        }

        // 应用排序
        applySorting(wrapper, queryReqDTO.getOrderBy(), queryReqDTO.getOrderDirection());

        // 执行分页查询
        IPage<CollectionRecordPO> poPage = collectionRecordMapper.selectPage(page, wrapper);

        // 转换为领域实体分页对象
        Page<CollectionRecord> collectionRecordPage = new Page<>(poPage.getCurrent(), poPage.getSize(), poPage.getTotal());
        List<CollectionRecord> collectionRecordList = poPage.getRecords().stream()
                .map(CollectionRecordPoConvert.INSTANCE::toEntity)
                .collect(Collectors.toList());
        collectionRecordPage.setRecords(collectionRecordList);

        return collectionRecordPage;
    }

    /**
     * 应用排序条件
     *
     * @param wrapper        查询包装器
     * @param orderBy        排序字段
     * @param orderDirection 排序方向
     */
    private void applySorting(LambdaQueryWrapper<CollectionRecordPO> wrapper, String orderBy, String orderDirection) {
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
                    wrapper.orderByAsc(CollectionRecordPO::getCreateTime);
                } else {
                    wrapper.orderByDesc(CollectionRecordPO::getCreateTime);
                }
                break;
            case "updateTime":
                if (isAsc) {
                    wrapper.orderByAsc(CollectionRecordPO::getUpdateTime);
                } else {
                    wrapper.orderByDesc(CollectionRecordPO::getUpdateTime);
                }
                break;
            case "collectionDate":
                if (isAsc) {
                    wrapper.orderByAsc(CollectionRecordPO::getCollectionDate);
                } else {
                    wrapper.orderByDesc(CollectionRecordPO::getCollectionDate);
                }
                break;
            case "collectionAmount":
                if (isAsc) {
                    wrapper.orderByAsc(CollectionRecordPO::getCollectionAmount);
                } else {
                    wrapper.orderByDesc(CollectionRecordPO::getCollectionAmount);
                }
                break;
            default:
                // 默认按创建时间倒序
                wrapper.orderByDesc(CollectionRecordPO::getCreateTime);
                break;
        }
    }

    @Override
    public BigDecimal sumMonthlyCollectedAmount(Long tenantId, Date startDate, Date endDate) {
        return collectionRecordMapper.sumMonthlyCollectedAmount(tenantId, startDate, endDate);
    }
}
