package com.erp.sale.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.common.tenant.TenantContextHolder;
import com.erp.sale.application.dto.req.SaleQuotePageQueryReqDTO;
import com.erp.sale.domain.entity.SaleQuote;
import com.erp.sale.domain.repository.SaleQuoteRepository;
import com.erp.sale.infrastructure.convert.SaleQuoteConvert;
import com.erp.sale.infrastructure.mapper.SaleQuoteItemMapper;
import com.erp.sale.infrastructure.mapper.SaleQuoteMapper;
import com.erp.sale.infrastructure.po.SaleQuoteItemPO;
import com.erp.sale.infrastructure.po.SaleQuotePO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 销售报价仓储实现
 * <p>基于MyBatis-Plus实现销售报价数据的持久化操作</p>
 */
@Repository
@RequiredArgsConstructor
public class SaleQuoteDBRepository implements SaleQuoteRepository {

    private final SaleQuoteMapper saleQuoteMapper;
    private final SaleQuoteItemMapper saleQuoteItemMapper;

    @Transactional
    @Override
    public SaleQuote save(SaleQuote saleQuote) {
        SaleQuotePO saleQuotePO = SaleQuoteConvert.INSTANCE.saleQuoteToPO(saleQuote);
        if (saleQuotePO.getId() == null) {
            saleQuoteMapper.insert(saleQuotePO);
        } else {
            saleQuoteMapper.updateById(saleQuotePO);
        }

        if (saleQuote.getItems() != null && !saleQuote.getItems().isEmpty()) {
            List<SaleQuoteItemPO> itemPOs = SaleQuoteConvert.INSTANCE.saleQuoteItemsToPOs(saleQuote);
            for (SaleQuoteItemPO itemPO : itemPOs) {
                if (itemPO.getId() == null) {
                    saleQuoteItemMapper.insert(itemPO);
                } else {
                    saleQuoteItemMapper.updateById(itemPO);
                }
            }
        }

        return findById(saleQuotePO.getId());
    }

    @Transactional
    @Override
    public void deleteById(Long id) {
        saleQuoteMapper.deleteById(id);
        LambdaQueryWrapper<SaleQuoteItemPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SaleQuoteItemPO::getSaleQuoteId, id);
        saleQuoteItemMapper.delete(wrapper);
    }

    @Override
    public SaleQuote findById(Long id) {
        SaleQuotePO saleQuotePO = saleQuoteMapper.selectById(id);
        if (saleQuotePO == null) {
            return null;
        }
        List<SaleQuoteItemPO> itemPOs = saleQuoteItemMapper.selectBySaleQuoteId(id);
        return SaleQuoteConvert.INSTANCE.saleQuotePOToEntity(saleQuotePO, itemPOs);
    }

    @Override
    public List<SaleQuote> findByCustomerId(Long customerId) {
        LambdaQueryWrapper<SaleQuotePO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SaleQuotePO::getCustomerId, customerId);
        List<SaleQuotePO> saleQuotePOs = saleQuoteMapper.selectList(wrapper);
        return saleQuotePOs.stream().map(po -> findById(po.getId())).toList();
    }

    @Override
    public List<SaleQuote> findByTenantId(Long tenantId) {
        LambdaQueryWrapper<SaleQuotePO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SaleQuotePO::getTenantId, tenantId);
        List<SaleQuotePO> saleQuotePOs = saleQuoteMapper.selectList(wrapper);
        return saleQuotePOs.stream().map(po -> findById(po.getId())).toList();
    }

    @Override
    public IPage<SaleQuote> pageQuery(SaleQuotePageQueryReqDTO queryReqDTO) {
        // 创建分页对象
        Page<SaleQuotePO> page = new Page<>(queryReqDTO.getPageNum(), queryReqDTO.getPageSize());

        // 构建查询条件
        LambdaQueryWrapper<SaleQuotePO> wrapper = new LambdaQueryWrapper<>();

        // 报价单编号模糊查询
        if (StringUtils.hasText(queryReqDTO.getQuoteNo())) {
            wrapper.like(SaleQuotePO::getQuoteNo, queryReqDTO.getQuoteNo());
        }

        // 客户ID精确匹配
        if (queryReqDTO.getCustomerId() != null) {
            wrapper.eq(SaleQuotePO::getCustomerId, queryReqDTO.getCustomerId());
        }

        // 租户隔离
        wrapper.eq(SaleQuotePO::getTenantId, TenantContextHolder.getTenantId());

        // 应用排序
        applySorting(wrapper, queryReqDTO.getOrderBy(), queryReqDTO.getOrderDirection());

        // 执行分页查询
        IPage<SaleQuotePO> poPage = saleQuoteMapper.selectPage(page, wrapper);

        // 转换为领域实体分页对象
        Page<SaleQuote> saleQuotePage = new Page<>(poPage.getCurrent(), poPage.getSize(), poPage.getTotal());
        List<SaleQuote> saleQuoteList = poPage.getRecords().stream()
                .map(po -> findById(po.getId()))
                .toList();
        saleQuotePage.setRecords(saleQuoteList);

        return saleQuotePage;
    }

    /**
     * 应用排序条件
     *
     * @param wrapper        查询包装器
     * @param orderBy        排序字段
     * @param orderDirection 排序方向
     */
    private void applySorting(LambdaQueryWrapper<SaleQuotePO> wrapper, String orderBy, String orderDirection) {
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
                    wrapper.orderByAsc(SaleQuotePO::getCreateTime);
                } else {
                    wrapper.orderByDesc(SaleQuotePO::getCreateTime);
                }
                break;
            case "updateTime":
                if (isAsc) {
                    wrapper.orderByAsc(SaleQuotePO::getUpdateTime);
                } else {
                    wrapper.orderByDesc(SaleQuotePO::getUpdateTime);
                }
                break;
            case "quoteDate":
                if (isAsc) {
                    wrapper.orderByAsc(SaleQuotePO::getQuoteDate);
                } else {
                    wrapper.orderByDesc(SaleQuotePO::getQuoteDate);
                }
                break;
            default:
                wrapper.orderByDesc(SaleQuotePO::getCreateTime);
                break;
        }
    }
}
