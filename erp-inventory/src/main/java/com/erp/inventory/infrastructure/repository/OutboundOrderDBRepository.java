package com.erp.inventory.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.common.tenant.TenantContextHolder;
import com.erp.inventory.domain.dto.req.OutboundOrderPageQueryReqDTO;
import com.erp.inventory.domain.entity.OutboundOrder;
import com.erp.inventory.domain.repository.OutboundOrderRepository;
import com.erp.inventory.infrastructure.convert.OutboundOrderPoConvert;
import com.erp.inventory.infrastructure.mapper.OutboundOrderItemMapper;
import com.erp.inventory.infrastructure.mapper.OutboundOrderMapper;
import com.erp.inventory.infrastructure.po.OutboundOrderItemPO;
import com.erp.inventory.infrastructure.po.OutboundOrderPO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 出库单仓储实现
 * <p>基于MyBatis-Plus实现出库单数据的持久化操作</p>
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class OutboundOrderDBRepository implements OutboundOrderRepository {

    private final OutboundOrderMapper outboundOrderMapper;
    private final OutboundOrderItemMapper outboundOrderItemMapper;

    @Transactional
    @Override
    public OutboundOrder save(OutboundOrder outboundOrder) {
        OutboundOrderPO outboundOrderPO = OutboundOrderPoConvert.INSTANCE.outboundOrderToPO(outboundOrder);
        log.debug("转换后的OutboundOrderPO - totalAmount: {}, outboundInfo.totalAmount: {}",
                outboundOrderPO.getTotalAmount(),
                outboundOrder.getOutboundInfo() != null ? outboundOrder.getOutboundInfo().getTotalAmount() : null);
        if (outboundOrderPO.getId() == null) {
            outboundOrderMapper.insert(outboundOrderPO);
        } else {
            outboundOrderMapper.updateById(outboundOrderPO);
        }

        if (outboundOrder.getItems() != null && !outboundOrder.getItems().isEmpty()) {
            List<OutboundOrderItemPO> itemPOs = OutboundOrderPoConvert.INSTANCE.outboundOrderItemsToPOs(outboundOrder);
            for (OutboundOrderItemPO itemPO : itemPOs) {
                itemPO.setOutboundOrderId(outboundOrderPO.getId());
                if (itemPO.getId() == null) {
                    outboundOrderItemMapper.insert(itemPO);
                } else {
                    outboundOrderItemMapper.updateById(itemPO);
                }
            }
        }

        return findById(outboundOrderPO.getId());
    }

    @Transactional
    @Override
    public void update(OutboundOrder outboundOrder) {
        OutboundOrderPO outboundOrderPO = OutboundOrderPoConvert.INSTANCE.outboundOrderToPO(outboundOrder);
        outboundOrderMapper.updateById(outboundOrderPO);

        if (outboundOrder.getItems() != null && !outboundOrder.getItems().isEmpty()) {
            List<OutboundOrderItemPO> itemPOs = OutboundOrderPoConvert.INSTANCE.outboundOrderItemsToPOs(outboundOrder);
            for (OutboundOrderItemPO itemPO : itemPOs) {
                itemPO.setOutboundOrderId(outboundOrderPO.getId());
                if (itemPO.getId() == null) {
                    outboundOrderItemMapper.insert(itemPO);
                } else {
                    outboundOrderItemMapper.updateById(itemPO);
                }
            }
        }
    }

    @Transactional
    @Override
    public void deleteById(Long id) {
        outboundOrderMapper.deleteById(id);
        LambdaQueryWrapper<OutboundOrderItemPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OutboundOrderItemPO::getOutboundOrderId, id);
        outboundOrderItemMapper.delete(wrapper);
    }

    @Override
    public OutboundOrder findById(Long id) {
        LambdaQueryWrapper<OutboundOrderPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OutboundOrderPO::getId, id);
        wrapper.eq(OutboundOrderPO::getTenantId, TenantContextHolder.getTenantId());
        OutboundOrderPO outboundOrderPO = outboundOrderMapper.selectOne(wrapper);
        if (outboundOrderPO == null) {
            return null;
        }
        List<OutboundOrderItemPO> itemPOs = outboundOrderItemMapper.selectByOutboundOrderId(id);
        return OutboundOrderPoConvert.INSTANCE.outboundOrderPOToEntity(outboundOrderPO, itemPOs);
    }

    @Override
    public List<OutboundOrder> findBySaleOrderId(Long saleOrderId) {
        LambdaQueryWrapper<OutboundOrderPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OutboundOrderPO::getSaleOrderId, saleOrderId);
        wrapper.eq(OutboundOrderPO::getTenantId, TenantContextHolder.getTenantId());
        List<OutboundOrderPO> outboundOrderPOs = outboundOrderMapper.selectList(wrapper);
        return outboundOrderPOs.stream().map(po -> findById(po.getId())).toList();
    }

    @Override
    public List<OutboundOrder> findByWarehouseId(Long warehouseId) {
        LambdaQueryWrapper<OutboundOrderPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OutboundOrderPO::getWarehouseId, warehouseId);
        wrapper.eq(OutboundOrderPO::getTenantId, TenantContextHolder.getTenantId());
        List<OutboundOrderPO> outboundOrderPOs = outboundOrderMapper.selectList(wrapper);
        return outboundOrderPOs.stream().map(po -> findById(po.getId())).toList();
    }

    @Override
    public List<OutboundOrder> findByStatus(Integer status) {
        LambdaQueryWrapper<OutboundOrderPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OutboundOrderPO::getStatus, status);
        wrapper.eq(OutboundOrderPO::getTenantId, TenantContextHolder.getTenantId());
        List<OutboundOrderPO> outboundOrderPOs = outboundOrderMapper.selectList(wrapper);
        return outboundOrderPOs.stream().map(po -> findById(po.getId())).toList();
    }

    @Override
    public List<OutboundOrder> findByTenantId(Long tenantId) {
        LambdaQueryWrapper<OutboundOrderPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OutboundOrderPO::getTenantId, tenantId);
        List<OutboundOrderPO> outboundOrderPOs = outboundOrderMapper.selectList(wrapper);
        return outboundOrderPOs.stream().map(po -> findById(po.getId())).toList();
    }

    @Override
    public List<OutboundOrder> findAll() {
        LambdaQueryWrapper<OutboundOrderPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OutboundOrderPO::getTenantId, TenantContextHolder.getTenantId());
        List<OutboundOrderPO> outboundOrderPOs = outboundOrderMapper.selectList(wrapper);
        return outboundOrderPOs.stream().map(po -> findById(po.getId())).toList();
    }

    @Override
    public IPage<OutboundOrder> pageQuery(OutboundOrderPageQueryReqDTO queryReqDTO) {
        // 构建分页对象
        Page<OutboundOrderPO> page = new Page<>(queryReqDTO.getPageNum(), queryReqDTO.getPageSize());

        // 构建查询条件
        LambdaQueryWrapper<OutboundOrderPO> wrapper = new LambdaQueryWrapper<>();

        // 出库单号模糊查询
        if (StringUtils.hasText(queryReqDTO.getOutboundNo())) {
            wrapper.like(OutboundOrderPO::getOutboundNo, queryReqDTO.getOutboundNo());
        }

        // 销售订单ID精确匹配
        if (queryReqDTO.getSaleOrderId() != null) {
            wrapper.eq(OutboundOrderPO::getSaleOrderId, queryReqDTO.getSaleOrderId());
        }

        // 仓库ID精确匹配
        if (queryReqDTO.getWarehouseId() != null) {
            wrapper.eq(OutboundOrderPO::getWarehouseId, queryReqDTO.getWarehouseId());
        }

        // 状态精确匹配
        if (queryReqDTO.getStatus() != null) {
            wrapper.eq(OutboundOrderPO::getStatus, queryReqDTO.getStatus());
        }

        // 出库日期范围查询
        if (queryReqDTO.getStartDate() != null) {
            wrapper.ge(OutboundOrderPO::getOutboundDate, queryReqDTO.getStartDate());
        }
        if (queryReqDTO.getEndDate() != null) {
            wrapper.le(OutboundOrderPO::getOutboundDate, queryReqDTO.getEndDate());
        }

        // 租户隔离
        wrapper.eq(OutboundOrderPO::getTenantId, TenantContextHolder.getTenantId());

        // 应用排序
        applySorting(wrapper, queryReqDTO.getOrderBy(), queryReqDTO.getOrderDirection());

        // 执行分页查询
        IPage<OutboundOrderPO> poPage = outboundOrderMapper.selectPage(page, wrapper);

        // 转换为领域实体分页对象
        Page<OutboundOrder> outboundOrderPage = new Page<>(poPage.getCurrent(), poPage.getSize(), poPage.getTotal());
        List<OutboundOrder> outboundOrderList = poPage.getRecords().stream()
                .map(po -> OutboundOrderPoConvert.INSTANCE.outboundOrderPOToEntity(po,
                        outboundOrderItemMapper.selectByOutboundOrderId(po.getId())))
                .collect(Collectors.toList());
        outboundOrderPage.setRecords(outboundOrderList);

        return outboundOrderPage;
    }

    /**
     * CAS更新出库单状态
     */
    public int casUpdateStatus(Long id, Integer expectedStatus, Integer newStatus) {
        return outboundOrderMapper.casUpdateStatus(id, expectedStatus, newStatus);
    }

    /**
     * 应用排序条件
     *
     * @param wrapper        查询包装器
     * @param orderBy        排序字段
     * @param orderDirection 排序方向
     */
    private void applySorting(LambdaQueryWrapper<OutboundOrderPO> wrapper, String orderBy, String orderDirection) {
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
                    wrapper.orderByAsc(OutboundOrderPO::getCreateTime);
                } else {
                    wrapper.orderByDesc(OutboundOrderPO::getCreateTime);
                }
                break;
            case "updateTime":
                if (isAsc) {
                    wrapper.orderByAsc(OutboundOrderPO::getUpdateTime);
                } else {
                    wrapper.orderByDesc(OutboundOrderPO::getUpdateTime);
                }
                break;
            case "outboundDate":
                if (isAsc) {
                    wrapper.orderByAsc(OutboundOrderPO::getOutboundDate);
                } else {
                    wrapper.orderByDesc(OutboundOrderPO::getOutboundDate);
                }
                break;
            default:
                wrapper.orderByDesc(OutboundOrderPO::getCreateTime);
                break;
        }
    }
}
