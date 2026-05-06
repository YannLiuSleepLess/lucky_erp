package com.erp.finance.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.common.tenant.TenantContextHolder;
import com.erp.finance.domain.dto.req.PaymentRecordPageQueryReqDTO;
import com.erp.finance.domain.entity.PaymentRecord;
import com.erp.finance.domain.repository.PaymentRecordRepository;
import com.erp.finance.infrastructure.convert.PaymentRecordPoConvert;
import com.erp.finance.infrastructure.mapper.PaymentRecordMapper;
import com.erp.finance.infrastructure.po.PaymentRecordPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 付款记录仓储实现
 * <p>基于MyBatis-Plus实现付款记录数据的持久化操作</p>
 */
@Repository
@RequiredArgsConstructor
public class PaymentRecordDBRepository implements PaymentRecordRepository {

    private final PaymentRecordMapper paymentRecordMapper;

    @Override
    public IPage<PaymentRecord> pageQuery(PaymentRecordPageQueryReqDTO queryReqDTO) {
        // 创建分页对象
        Page<PaymentRecordPO> page = new Page<>(queryReqDTO.getPageNum(), queryReqDTO.getPageSize());

        // 构建查询条件
        LambdaQueryWrapper<PaymentRecordPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PaymentRecordPO::getTenantId, TenantContextHolder.getTenantId());

        // 付款单号模糊查询
        if (StringUtils.hasText(queryReqDTO.getPaymentNo())) {
            wrapper.like(PaymentRecordPO::getPaymentNo, queryReqDTO.getPaymentNo());
        }

        // 付款方式精确匹配
        if (StringUtils.hasText(queryReqDTO.getPaymentMethod())) {
            wrapper.eq(PaymentRecordPO::getPaymentMethod, queryReqDTO.getPaymentMethod());
        }

        // 付款日期范围查询
        if (queryReqDTO.getPaymentDateStart() != null) {
            wrapper.ge(PaymentRecordPO::getPaymentDate, queryReqDTO.getPaymentDateStart());
        }
        if (queryReqDTO.getPaymentDateEnd() != null) {
            wrapper.le(PaymentRecordPO::getPaymentDate, queryReqDTO.getPaymentDateEnd());
        }

        // 应用排序
        applySorting(wrapper, queryReqDTO.getOrderBy(), queryReqDTO.getOrderDirection());

        // 执行分页查询
        IPage<PaymentRecordPO> poPage = paymentRecordMapper.selectPage(page, wrapper);

        // 转换为领域实体分页对象
        Page<PaymentRecord> paymentRecordPage = new Page<>(poPage.getCurrent(), poPage.getSize(), poPage.getTotal());
        List<PaymentRecord> paymentRecordList = poPage.getRecords().stream()
                .map(PaymentRecordPoConvert.INSTANCE::toEntity)
                .collect(Collectors.toList());
        paymentRecordPage.setRecords(paymentRecordList);

        return paymentRecordPage;
    }

    /**
     * 应用排序条件
     *
     * @param wrapper        查询包装器
     * @param orderBy        排序字段
     * @param orderDirection 排序方向
     */
    private void applySorting(LambdaQueryWrapper<PaymentRecordPO> wrapper, String orderBy, String orderDirection) {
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
                    wrapper.orderByAsc(PaymentRecordPO::getCreateTime);
                } else {
                    wrapper.orderByDesc(PaymentRecordPO::getCreateTime);
                }
                break;
            case "updateTime":
                if (isAsc) {
                    wrapper.orderByAsc(PaymentRecordPO::getUpdateTime);
                } else {
                    wrapper.orderByDesc(PaymentRecordPO::getUpdateTime);
                }
                break;
            case "paymentDate":
                if (isAsc) {
                    wrapper.orderByAsc(PaymentRecordPO::getPaymentDate);
                } else {
                    wrapper.orderByDesc(PaymentRecordPO::getPaymentDate);
                }
                break;
            case "paymentAmount":
                if (isAsc) {
                    wrapper.orderByAsc(PaymentRecordPO::getPaymentAmount);
                } else {
                    wrapper.orderByDesc(PaymentRecordPO::getPaymentAmount);
                }
                break;
            default:
                // 默认按创建时间倒序
                wrapper.orderByDesc(PaymentRecordPO::getCreateTime);
                break;
        }
    }

    @Override
    public java.math.BigDecimal sumMonthlyPaymentAmount(Long tenantId, java.util.Date startDate, java.util.Date endDate) {
        return paymentRecordMapper.sumMonthlyPaymentAmount(tenantId, startDate, endDate);
    }
}
