package com.erp.sale.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.common.exception.BusinessException;
import com.erp.common.tenant.TenantContextHolder;
import com.erp.sale.domain.dto.req.SaleQuotePageQueryReqDTO;
import com.erp.sale.domain.entity.SaleQuote;
import com.erp.sale.domain.repository.SaleQuoteRepository;
import com.erp.sale.exception.SaleErrorCodeEnum;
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
    public SaleQuote insert(SaleQuote saleQuote) {
        // 新增时ID必须为null
        if (saleQuote.getId() != null) {
            throw new BusinessException(SaleErrorCodeEnum.SALE_QUOTE_ID_REQUIRED);
        }

        SaleQuotePO saleQuotePO = SaleQuoteConvert.INSTANCE.saleQuoteToPO(saleQuote);
        // 新增：插入后获取生成的ID
        saleQuoteMapper.insert(saleQuotePO);
        saleQuote.setId(saleQuotePO.getId());

        // 保存明细项
        if (saleQuote.getItems() != null && !saleQuote.getItems().isEmpty()) {
            for (var item : saleQuote.getItems()) {
                SaleQuoteItemPO itemPO = SaleQuoteConvert.INSTANCE.saleQuoteItemToPO(item);
                // 设置外键关联
                itemPO.setSaleQuoteId(saleQuotePO.getId());
                // 清空ID，确保作为新记录插入
                itemPO.setId(null);
                saleQuoteItemMapper.insert(itemPO);
            }
        }

        return findById(saleQuotePO.getId());
    }

    @Transactional
    @Override
    public SaleQuote update(SaleQuote saleQuote) {
        // 更新时ID不能为null
        if (saleQuote.getId() == null) {
            throw new BusinessException(SaleErrorCodeEnum.SALE_QUOTE_ID_REQUIRED);
        }

        // 验证报价单是否存在
        SaleQuotePO existingPO = saleQuoteMapper.selectById(saleQuote.getId());
        if (existingPO == null) {
            throw new BusinessException(SaleErrorCodeEnum.SALE_QUOTE_NOT_FOUND);
        }

        SaleQuotePO saleQuotePO = SaleQuoteConvert.INSTANCE.saleQuoteToPO(saleQuote);
        // 更新主表
        saleQuoteMapper.updateById(saleQuotePO);

        // 处理明细项：先删除旧的，再插入新的
        if (saleQuote.getItems() != null) {
            // 删除旧的明细项
            LambdaQueryWrapper<SaleQuoteItemPO> deleteWrapper = new LambdaQueryWrapper<>();
            deleteWrapper.eq(SaleQuoteItemPO::getSaleQuoteId, saleQuote.getId());
            saleQuoteItemMapper.delete(deleteWrapper);

            // 插入新的明细项
            for (var item : saleQuote.getItems()) {
                SaleQuoteItemPO itemPO = SaleQuoteConvert.INSTANCE.saleQuoteItemToPO(item);
                // 设置外键关联
                itemPO.setSaleQuoteId(saleQuotePO.getId());
                // 清空ID，作为新记录插入
                itemPO.setId(null);
                saleQuoteItemMapper.insert(itemPO);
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

    @Transactional
    @Override
    public void updateStatus(Long id, Integer status) {
        SaleQuotePO saleQuotePO = new SaleQuotePO();
        saleQuotePO.setId(id);
        saleQuotePO.setStatus(status);
        saleQuoteMapper.updateById(saleQuotePO);
    }
}
