package com.erp.inventory.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.common.tenant.TenantContextHolder;
import com.erp.inventory.domain.dto.req.TransferOrderPageQueryReqDTO;
import com.erp.inventory.domain.entity.TransferOrder;
import com.erp.inventory.domain.repository.TransferOrderRepository;
import com.erp.inventory.infrastructure.convert.TransferOrderPoConvert;
import com.erp.inventory.infrastructure.mapper.TransferOrderItemMapper;
import com.erp.inventory.infrastructure.mapper.TransferOrderMapper;
import com.erp.inventory.infrastructure.po.TransferOrderItemPO;
import com.erp.inventory.infrastructure.po.TransferOrderPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 调拨单仓储实现
 * <p>基于MyBatis-Plus实现调拨单数据的持久化操作</p>
 */
@Repository
@RequiredArgsConstructor
public class TransferOrderDBRepository implements TransferOrderRepository {

    private final TransferOrderMapper transferOrderMapper;
    private final TransferOrderItemMapper transferOrderItemMapper;

    @Transactional
    @Override
    public TransferOrder save(TransferOrder transferOrder) {
        TransferOrderPO transferOrderPO = TransferOrderPoConvert.INSTANCE.transferOrderToPO(transferOrder);
        if (transferOrderPO.getId() == null) {
            transferOrderMapper.insert(transferOrderPO);
        } else {
            transferOrderMapper.updateById(transferOrderPO);
        }

        if (transferOrder.getItems() != null && !transferOrder.getItems().isEmpty()) {
            List<TransferOrderItemPO> itemPOs = TransferOrderPoConvert.INSTANCE.transferOrderItemsToPOs(transferOrder);
            for (TransferOrderItemPO itemPO : itemPOs) {
                itemPO.setTransferOrderId(transferOrderPO.getId());
                if (itemPO.getId() == null) {
                    transferOrderItemMapper.insert(itemPO);
                } else {
                    transferOrderItemMapper.updateById(itemPO);
                }
            }
        }

        return findById(transferOrderPO.getId());
    }

    @Transactional
    @Override
    public void update(TransferOrder transferOrder) {
        TransferOrderPO transferOrderPO = TransferOrderPoConvert.INSTANCE.transferOrderToPO(transferOrder);
        transferOrderMapper.updateById(transferOrderPO);

        if (transferOrder.getItems() != null && !transferOrder.getItems().isEmpty()) {
            List<TransferOrderItemPO> itemPOs = TransferOrderPoConvert.INSTANCE.transferOrderItemsToPOs(transferOrder);
            for (TransferOrderItemPO itemPO : itemPOs) {
                itemPO.setTransferOrderId(transferOrderPO.getId());
                if (itemPO.getId() == null) {
                    transferOrderItemMapper.insert(itemPO);
                } else {
                    transferOrderItemMapper.updateById(itemPO);
                }
            }
        }
    }

    @Transactional
    @Override
    public void deleteById(Long id) {
        transferOrderMapper.deleteById(id);
        LambdaQueryWrapper<TransferOrderItemPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TransferOrderItemPO::getTransferOrderId, id);
        transferOrderItemMapper.delete(wrapper);
    }

    @Override
    public TransferOrder findById(Long id) {
        LambdaQueryWrapper<TransferOrderPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TransferOrderPO::getId, id);
        wrapper.eq(TransferOrderPO::getTenantId, TenantContextHolder.getTenantId());
        TransferOrderPO transferOrderPO = transferOrderMapper.selectOne(wrapper);
        if (transferOrderPO == null) {
            return null;
        }
        List<TransferOrderItemPO> itemPOs = transferOrderItemMapper.selectByTransferOrderId(id);
        return TransferOrderPoConvert.INSTANCE.transferOrderPOToEntity(transferOrderPO, itemPOs);
    }

    @Override
    public List<TransferOrder> findBySourceWarehouseId(Long sourceWarehouseId) {
        LambdaQueryWrapper<TransferOrderPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TransferOrderPO::getSourceWarehouseId, sourceWarehouseId);
        wrapper.eq(TransferOrderPO::getTenantId, TenantContextHolder.getTenantId());
        List<TransferOrderPO> transferOrderPOs = transferOrderMapper.selectList(wrapper);
        return transferOrderPOs.stream().map(po -> findById(po.getId())).toList();
    }

    @Override
    public List<TransferOrder> findByTargetWarehouseId(Long targetWarehouseId) {
        LambdaQueryWrapper<TransferOrderPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TransferOrderPO::getTargetWarehouseId, targetWarehouseId);
        wrapper.eq(TransferOrderPO::getTenantId, TenantContextHolder.getTenantId());
        List<TransferOrderPO> transferOrderPOs = transferOrderMapper.selectList(wrapper);
        return transferOrderPOs.stream().map(po -> findById(po.getId())).toList();
    }

    @Override
    public List<TransferOrder> findByStatus(Integer status) {
        LambdaQueryWrapper<TransferOrderPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TransferOrderPO::getStatus, status);
        wrapper.eq(TransferOrderPO::getTenantId, TenantContextHolder.getTenantId());
        List<TransferOrderPO> transferOrderPOs = transferOrderMapper.selectList(wrapper);
        return transferOrderPOs.stream().map(po -> findById(po.getId())).toList();
    }

    @Override
    public List<TransferOrder> findByTenantId(Long tenantId) {
        LambdaQueryWrapper<TransferOrderPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TransferOrderPO::getTenantId, tenantId);
        List<TransferOrderPO> transferOrderPOs = transferOrderMapper.selectList(wrapper);
        return transferOrderPOs.stream().map(po -> findById(po.getId())).toList();
    }

    @Override
    public List<TransferOrder> findAll() {
        LambdaQueryWrapper<TransferOrderPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TransferOrderPO::getTenantId, TenantContextHolder.getTenantId());
        List<TransferOrderPO> transferOrderPOs = transferOrderMapper.selectList(wrapper);
        return transferOrderPOs.stream().map(po -> findById(po.getId())).toList();
    }

    @Override
    public IPage<TransferOrder> pageQuery(TransferOrderPageQueryReqDTO queryReqDTO) {
        // 构建分页对象
        Page<TransferOrderPO> page = new Page<>(queryReqDTO.getPageNum(), queryReqDTO.getPageSize());

        // 构建查询条件
        LambdaQueryWrapper<TransferOrderPO> wrapper = new LambdaQueryWrapper<>();

        // 调拨单号模糊查询
        if (StringUtils.hasText(queryReqDTO.getTransferNo())) {
            wrapper.like(TransferOrderPO::getTransferNo, queryReqDTO.getTransferNo());
        }

        // 源仓库ID精确匹配
        if (queryReqDTO.getSourceWarehouseId() != null) {
            wrapper.eq(TransferOrderPO::getSourceWarehouseId, queryReqDTO.getSourceWarehouseId());
        }

        // 目标仓库ID精确匹配
        if (queryReqDTO.getTargetWarehouseId() != null) {
            wrapper.eq(TransferOrderPO::getTargetWarehouseId, queryReqDTO.getTargetWarehouseId());
        }

        // 状态精确匹配
        if (queryReqDTO.getStatus() != null) {
            wrapper.eq(TransferOrderPO::getStatus, queryReqDTO.getStatus());
        }

        // 调拨日期范围查询
        if (queryReqDTO.getStartDate() != null) {
            wrapper.ge(TransferOrderPO::getTransferDate, queryReqDTO.getStartDate());
        }
        if (queryReqDTO.getEndDate() != null) {
            wrapper.le(TransferOrderPO::getTransferDate, queryReqDTO.getEndDate());
        }

        // 租户隔离
        wrapper.eq(TransferOrderPO::getTenantId, TenantContextHolder.getTenantId());

        // 应用排序
        applySorting(wrapper, queryReqDTO.getOrderBy(), queryReqDTO.getOrderDirection());

        // 执行分页查询
        IPage<TransferOrderPO> poPage = transferOrderMapper.selectPage(page, wrapper);

        // 转换为领域实体分页对象（不加载明细项）
        Page<TransferOrder> transferOrderPage = new Page<>(poPage.getCurrent(), poPage.getSize(), poPage.getTotal());
        List<TransferOrder> transferOrderList = poPage.getRecords().stream()
                .map(po -> TransferOrderPoConvert.INSTANCE.transferOrderPOToEntity(po))
                .collect(Collectors.toList());
        transferOrderPage.setRecords(transferOrderList);

        return transferOrderPage;
    }

    /**
     * CAS更新调拨单状态
     */
    public int casUpdateStatus(Long id, Integer expectedStatus, Integer newStatus) {
        return transferOrderMapper.casUpdateStatus(id, expectedStatus, newStatus);
    }

    /**
     * 应用排序条件
     *
     * @param wrapper        查询包装器
     * @param orderBy        排序字段
     * @param orderDirection 排序方向
     */
    private void applySorting(LambdaQueryWrapper<TransferOrderPO> wrapper, String orderBy, String orderDirection) {
        // 默认按创建时间倒序
        if (!StringUtils.hasText(orderBy)) {
            orderBy = "createTime";
        }
        if (!StringUtils.hasText(orderDirection)) {
            orderDirection = "DESC";
        }

        // 根据排序字段和方向应用排序
        if ("ASC".equalsIgnoreCase(orderDirection)) {
            switch (orderBy) {
                case "createTime":
                    wrapper.orderByAsc(TransferOrderPO::getCreateTime);
                    break;
                case "transferDate":
                    wrapper.orderByAsc(TransferOrderPO::getTransferDate);
                    break;
                case "transferNo":
                    wrapper.orderByAsc(TransferOrderPO::getTransferNo);
                    break;
                default:
                    wrapper.orderByAsc(TransferOrderPO::getCreateTime);
                    break;
            }
        } else {
            switch (orderBy) {
                case "createTime":
                    wrapper.orderByDesc(TransferOrderPO::getCreateTime);
                    break;
                case "transferDate":
                    wrapper.orderByDesc(TransferOrderPO::getTransferDate);
                    break;
                case "transferNo":
                    wrapper.orderByDesc(TransferOrderPO::getTransferNo);
                    break;
                default:
                    wrapper.orderByDesc(TransferOrderPO::getCreateTime);
                    break;
            }
        }
    }
}
