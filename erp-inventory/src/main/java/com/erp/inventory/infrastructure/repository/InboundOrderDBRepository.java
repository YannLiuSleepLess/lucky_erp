package com.erp.inventory.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.common.tenant.TenantContextHolder;
import com.erp.inventory.domain.dto.req.InboundOrderPageQueryReqDTO;
import com.erp.inventory.domain.entity.InboundOrder;
import com.erp.inventory.domain.repository.InboundOrderRepository;
import com.erp.inventory.infrastructure.convert.InboundOrderPoConvert;
import com.erp.inventory.infrastructure.mapper.InboundOrderItemMapper;
import com.erp.inventory.infrastructure.mapper.InboundOrderMapper;
import com.erp.inventory.infrastructure.po.InboundOrderItemPO;
import com.erp.inventory.infrastructure.po.InboundOrderPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 入库单仓储实现
 * <p>基于MyBatis-Plus实现入库单数据的持久化操作</p>
 */
@Repository
@RequiredArgsConstructor
public class InboundOrderDBRepository implements InboundOrderRepository {

    private final InboundOrderMapper inboundOrderMapper;
    private final InboundOrderItemMapper inboundOrderItemMapper;

    @Transactional
    @Override
    public InboundOrder save(InboundOrder inboundOrder) {
        InboundOrderPO inboundOrderPO = InboundOrderPoConvert.INSTANCE.inboundOrderToPO(inboundOrder);
        if (inboundOrderPO.getId() == null) {
            inboundOrderMapper.insert(inboundOrderPO);
        } else {
            inboundOrderMapper.updateById(inboundOrderPO);
        }

        if (inboundOrder.getItems() != null && !inboundOrder.getItems().isEmpty()) {
            List<InboundOrderItemPO> itemPOs = InboundOrderPoConvert.INSTANCE.inboundOrderItemsToPOs(inboundOrder);
            for (InboundOrderItemPO itemPO : itemPOs) {
                itemPO.setInboundOrderId(inboundOrderPO.getId());
                if (itemPO.getId() == null) {
                    inboundOrderItemMapper.insert(itemPO);
                } else {
                    inboundOrderItemMapper.updateById(itemPO);
                }
            }
        }

        return findById(inboundOrderPO.getId());
    }

    @Transactional
    @Override
    public void update(InboundOrder inboundOrder) {
        InboundOrderPO inboundOrderPO = InboundOrderPoConvert.INSTANCE.inboundOrderToPO(inboundOrder);
        inboundOrderMapper.updateById(inboundOrderPO);

        if (inboundOrder.getItems() != null && !inboundOrder.getItems().isEmpty()) {
            List<InboundOrderItemPO> itemPOs = InboundOrderPoConvert.INSTANCE.inboundOrderItemsToPOs(inboundOrder);
            for (InboundOrderItemPO itemPO : itemPOs) {
                itemPO.setInboundOrderId(inboundOrderPO.getId());
                if (itemPO.getId() == null) {
                    inboundOrderItemMapper.insert(itemPO);
                } else {
                    inboundOrderItemMapper.updateById(itemPO);
                }
            }
        }
    }

    @Transactional
    @Override
    public void deleteById(Long id) {
        inboundOrderMapper.deleteById(id);
        LambdaQueryWrapper<InboundOrderItemPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InboundOrderItemPO::getInboundOrderId, id);
        inboundOrderItemMapper.delete(wrapper);
    }

    @Override
    public InboundOrder findById(Long id) {
        LambdaQueryWrapper<InboundOrderPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InboundOrderPO::getId, id);
        wrapper.eq(InboundOrderPO::getTenantId, TenantContextHolder.getTenantId());
        InboundOrderPO inboundOrderPO = inboundOrderMapper.selectOne(wrapper);
        if (inboundOrderPO == null) {
            return null;
        }
        List<InboundOrderItemPO> itemPOs = inboundOrderItemMapper.selectByInboundOrderId(id);
        return InboundOrderPoConvert.INSTANCE.inboundOrderPOToEntity(inboundOrderPO, itemPOs);
    }

    @Override
    public List<InboundOrder> findByPurchaseOrderId(Long purchaseOrderId) {
        LambdaQueryWrapper<InboundOrderPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InboundOrderPO::getPurchaseOrderId, purchaseOrderId);
        wrapper.eq(InboundOrderPO::getTenantId, TenantContextHolder.getTenantId());
        List<InboundOrderPO> inboundOrderPOs = inboundOrderMapper.selectList(wrapper);
        return inboundOrderPOs.stream().map(po -> findById(po.getId())).toList();
    }

    @Override
    public List<InboundOrder> findByWarehouseId(Long warehouseId) {
        LambdaQueryWrapper<InboundOrderPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InboundOrderPO::getWarehouseId, warehouseId);
        wrapper.eq(InboundOrderPO::getTenantId, TenantContextHolder.getTenantId());
        List<InboundOrderPO> inboundOrderPOs = inboundOrderMapper.selectList(wrapper);
        return inboundOrderPOs.stream().map(po -> findById(po.getId())).toList();
    }

    @Override
    public List<InboundOrder> findByStatus(Integer status) {
        LambdaQueryWrapper<InboundOrderPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InboundOrderPO::getStatus, status);
        wrapper.eq(InboundOrderPO::getTenantId, TenantContextHolder.getTenantId());
        List<InboundOrderPO> inboundOrderPOs = inboundOrderMapper.selectList(wrapper);
        return inboundOrderPOs.stream().map(po -> findById(po.getId())).toList();
    }

    @Override
    public List<InboundOrder> findByTenantId(Long tenantId) {
        LambdaQueryWrapper<InboundOrderPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InboundOrderPO::getTenantId, tenantId);
        List<InboundOrderPO> inboundOrderPOs = inboundOrderMapper.selectList(wrapper);
        return inboundOrderPOs.stream().map(po -> findById(po.getId())).toList();
    }

    @Override
    public List<InboundOrder> findAll() {
        LambdaQueryWrapper<InboundOrderPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InboundOrderPO::getTenantId, TenantContextHolder.getTenantId());
        List<InboundOrderPO> inboundOrderPOs = inboundOrderMapper.selectList(wrapper);
        return inboundOrderPOs.stream().map(po -> findById(po.getId())).toList();
    }

    @Override
    public IPage<InboundOrder> pageQuery(InboundOrderPageQueryReqDTO queryReqDTO) {
        // 构建分页对象
        Page<InboundOrderPO> page = new Page<>(queryReqDTO.getPageNum(), queryReqDTO.getPageSize());

        // 构建查询条件
        LambdaQueryWrapper<InboundOrderPO> wrapper = new LambdaQueryWrapper<>();

        // 入库单号模糊查询
        if (StringUtils.hasText(queryReqDTO.getInboundNo())) {
            wrapper.like(InboundOrderPO::getInboundNo, queryReqDTO.getInboundNo());
        }

        // 采购订单ID精确匹配
        if (queryReqDTO.getPurchaseOrderId() != null) {
            wrapper.eq(InboundOrderPO::getPurchaseOrderId, queryReqDTO.getPurchaseOrderId());
        }

        // 仓库ID精确匹配
        if (queryReqDTO.getWarehouseId() != null) {
            wrapper.eq(InboundOrderPO::getWarehouseId, queryReqDTO.getWarehouseId());
        }

        // 状态精确匹配
        if (queryReqDTO.getStatus() != null) {
            wrapper.eq(InboundOrderPO::getStatus, queryReqDTO.getStatus());
        }

        // 入库日期范围查询
        if (queryReqDTO.getStartDate() != null) {
            wrapper.ge(InboundOrderPO::getInboundDate, queryReqDTO.getStartDate());
        }
        if (queryReqDTO.getEndDate() != null) {
            wrapper.le(InboundOrderPO::getInboundDate, queryReqDTO.getEndDate());
        }

        // 租户隔离
        wrapper.eq(InboundOrderPO::getTenantId, TenantContextHolder.getTenantId());

        // 应用排序
        applySorting(wrapper, queryReqDTO.getOrderBy(), queryReqDTO.getOrderDirection());

        // 执行分页查询
        IPage<InboundOrderPO> poPage = inboundOrderMapper.selectPage(page, wrapper);

        // 转换为领域实体分页对象
        Page<InboundOrder> inboundOrderPage = new Page<>(poPage.getCurrent(), poPage.getSize(), poPage.getTotal());
        List<InboundOrder> inboundOrderList = poPage.getRecords().stream()
                .map(po -> InboundOrderPoConvert.INSTANCE.inboundOrderPOToEntity(po,
                        inboundOrderItemMapper.selectByInboundOrderId(po.getId())))
                .collect(Collectors.toList());
        inboundOrderPage.setRecords(inboundOrderList);

        return inboundOrderPage;
    }

    /**
     * CAS更新入库单状态
     */
    public int casUpdateStatus(Long id, Integer expectedStatus, Integer newStatus) {
        return inboundOrderMapper.casUpdateStatus(id, expectedStatus, newStatus);
    }

    /**
     * 应用排序条件
     *
     * @param wrapper        查询包装器
     * @param orderBy        排序字段
     * @param orderDirection 排序方向
     */
    private void applySorting(LambdaQueryWrapper<InboundOrderPO> wrapper, String orderBy, String orderDirection) {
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
                    wrapper.orderByAsc(InboundOrderPO::getCreateTime);
                } else {
                    wrapper.orderByDesc(InboundOrderPO::getCreateTime);
                }
                break;
            case "updateTime":
                if (isAsc) {
                    wrapper.orderByAsc(InboundOrderPO::getUpdateTime);
                } else {
                    wrapper.orderByDesc(InboundOrderPO::getUpdateTime);
                }
                break;
            case "inboundDate":
                if (isAsc) {
                    wrapper.orderByAsc(InboundOrderPO::getInboundDate);
                } else {
                    wrapper.orderByDesc(InboundOrderPO::getInboundDate);
                }
                break;
            default:
                wrapper.orderByDesc(InboundOrderPO::getCreateTime);
                break;
        }
    }
}
