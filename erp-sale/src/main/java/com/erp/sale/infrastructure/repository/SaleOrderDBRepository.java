package com.erp.sale.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.common.tenant.TenantContextHolder;
import com.erp.sale.domain.dto.req.SaleOrderPageQueryReqDTO;
import com.erp.sale.domain.entity.SaleOrder;
import com.erp.sale.domain.repository.SaleOrderRepository;
import com.erp.sale.infrastructure.convert.SaleOrderConvert;
import com.erp.sale.infrastructure.mapper.SaleOrderItemMapper;
import com.erp.sale.infrastructure.mapper.SaleOrderMapper;
import com.erp.sale.infrastructure.po.SaleOrderItemPO;
import com.erp.sale.infrastructure.po.SaleOrderPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 销售订单仓储实现
 * <p>基于MyBatis-Plus实现销售订单数据的持久化操作</p>
 */
@Repository
@RequiredArgsConstructor
public class SaleOrderDBRepository implements SaleOrderRepository {

    private final SaleOrderMapper saleOrderMapper;
    private final SaleOrderItemMapper saleOrderItemMapper;

    @Transactional
    @Override
    public SaleOrder save(SaleOrder saleOrder) {
        SaleOrderPO saleOrderPO = SaleOrderConvert.INSTANCE.saleOrderToPO(saleOrder);
        if (saleOrderPO.getId() == null) {
            saleOrderMapper.insert(saleOrderPO);
        } else {
            saleOrderMapper.updateById(saleOrderPO);
        }

        if (saleOrder.getItems() != null && !saleOrder.getItems().isEmpty()) {
            List<SaleOrderItemPO> itemPOs = SaleOrderConvert.INSTANCE.saleOrderItemsToPOs(saleOrder);
            for (SaleOrderItemPO itemPO : itemPOs) {
                // 设置外键：销售订单ID
                itemPO.setSaleOrderId(saleOrderPO.getId());
                if (itemPO.getId() == null) {
                    saleOrderItemMapper.insert(itemPO);
                } else {
                    saleOrderItemMapper.updateById(itemPO);
                }
            }
        }

        return findById(saleOrderPO.getId());
    }

    @Transactional
    @Override
    public void deleteById(Long id) {
        saleOrderMapper.deleteById(id);
        LambdaQueryWrapper<SaleOrderItemPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SaleOrderItemPO::getSaleOrderId, id);
        saleOrderItemMapper.delete(wrapper);
    }

    @Override
    public SaleOrder findById(Long id) {
        SaleOrderPO saleOrderPO = saleOrderMapper.selectById(id);
        if (saleOrderPO == null) {
            return null;
        }
        List<SaleOrderItemPO> itemPOs = saleOrderItemMapper.selectBySaleOrderId(id);
        return SaleOrderConvert.INSTANCE.saleOrderPOToEntity(saleOrderPO, itemPOs);
    }

    @Override
    public List<SaleOrder> findByCustomerId(Long customerId) {
        LambdaQueryWrapper<SaleOrderPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SaleOrderPO::getCustomerId, customerId);
        List<SaleOrderPO> saleOrderPOs = saleOrderMapper.selectList(wrapper);
        return saleOrderPOs.stream().map(po -> findById(po.getId())).toList();
    }

    @Override
    public List<SaleOrder> findByStatus(Integer status) {
        LambdaQueryWrapper<SaleOrderPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SaleOrderPO::getStatus, status);
        List<SaleOrderPO> saleOrderPOs = saleOrderMapper.selectList(wrapper);
        return saleOrderPOs.stream().map(po -> findById(po.getId())).toList();
    }

    @Override
    public List<SaleOrder> findByTenantId(Long tenantId) {
        LambdaQueryWrapper<SaleOrderPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SaleOrderPO::getTenantId, tenantId);
        List<SaleOrderPO> saleOrderPOs = saleOrderMapper.selectList(wrapper);
        return saleOrderPOs.stream().map(po -> findById(po.getId())).toList();
    }

    @Override
    public IPage<SaleOrder> pageQuery(SaleOrderPageQueryReqDTO queryReqDTO) {
        // 创建分页对象
        Page<SaleOrderPO> page = new Page<>(queryReqDTO.getPageNum(), queryReqDTO.getPageSize());

        // 构建查询条件
        LambdaQueryWrapper<SaleOrderPO> wrapper = new LambdaQueryWrapper<>();

        // 订单编号模糊查询
        if (StringUtils.hasText(queryReqDTO.getOrderNo())) {
            wrapper.like(SaleOrderPO::getOrderNo, queryReqDTO.getOrderNo());
        }

        // 客户ID精确匹配
        if (queryReqDTO.getCustomerId() != null) {
            wrapper.eq(SaleOrderPO::getCustomerId, queryReqDTO.getCustomerId());
        }

        // 状态精确匹配
        if (queryReqDTO.getStatus() != null) {
            wrapper.eq(SaleOrderPO::getStatus, queryReqDTO.getStatus());
        }

        // 租户隔离
        wrapper.eq(SaleOrderPO::getTenantId, TenantContextHolder.getTenantId());

        // 应用排序
        applySorting(wrapper, queryReqDTO.getOrderBy(), queryReqDTO.getOrderDirection());

        // 执行分页查询
        IPage<SaleOrderPO> poPage = saleOrderMapper.selectPage(page, wrapper);

        // 转换为领域实体分页对象
        Page<SaleOrder> saleOrderPage = new Page<>(poPage.getCurrent(), poPage.getSize(), poPage.getTotal());
        List<SaleOrder> saleOrderList = poPage.getRecords().stream()
                .map(po -> findById(po.getId()))
                .toList();
        saleOrderPage.setRecords(saleOrderList);

        return saleOrderPage;
    }

    /**
     * 应用排序条件
     *
     * @param wrapper        查询包装器
     * @param orderBy        排序字段
     * @param orderDirection 排序方向
     */
    private void applySorting(LambdaQueryWrapper<SaleOrderPO> wrapper, String orderBy, String orderDirection) {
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
                    wrapper.orderByAsc(SaleOrderPO::getCreateTime);
                } else {
                    wrapper.orderByDesc(SaleOrderPO::getCreateTime);
                }
                break;
            case "updateTime":
                if (isAsc) {
                    wrapper.orderByAsc(SaleOrderPO::getUpdateTime);
                } else {
                    wrapper.orderByDesc(SaleOrderPO::getUpdateTime);
                }
                break;
            case "saleDate":
                if (isAsc) {
                    wrapper.orderByAsc(SaleOrderPO::getSaleDate);
                } else {
                    wrapper.orderByDesc(SaleOrderPO::getSaleDate);
                }
                break;
            case "totalAmount":
                if (isAsc) {
                    wrapper.orderByAsc(SaleOrderPO::getTotalAmount);
                } else {
                    wrapper.orderByDesc(SaleOrderPO::getTotalAmount);
                }
                break;
            default:
                wrapper.orderByDesc(SaleOrderPO::getCreateTime);
                break;
        }
    }
}
