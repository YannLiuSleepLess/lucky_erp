package com.erp.purchase.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.common.tenant.TenantContextHolder;
import com.erp.purchase.domain.dto.req.PurchaseOrderPageQueryReqDTO;
import com.erp.purchase.domain.entity.PurchaseOrder;
import com.erp.purchase.domain.repository.PurchaseOrderRepository;
import com.erp.purchase.infrastructure.convert.PurchaseOrderPoConvert;
import com.erp.purchase.infrastructure.mapper.PurchaseOrderItemMapper;
import com.erp.purchase.infrastructure.mapper.PurchaseOrderMapper;
import com.erp.purchase.infrastructure.po.PurchaseOrderItemPO;
import com.erp.purchase.infrastructure.po.PurchaseOrderPO;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 采购订单仓储实现
 * <p>基于MyBatis-Plus实现采购订单数据的持久化操作</p>
 */
@Repository
@RequiredArgsConstructor
public class PurchaseOrderDBRepository implements PurchaseOrderRepository {

    private final PurchaseOrderMapper purchaseOrderMapper;
    private final PurchaseOrderItemMapper purchaseOrderItemMapper;
    private final JdbcTemplate jdbcTemplate;

    @Transactional
    @Override
    public PurchaseOrder save(PurchaseOrder purchaseOrder) {
        PurchaseOrderPO purchaseOrderPO = PurchaseOrderPoConvert.INSTANCE.purchaseOrderToPO(purchaseOrder);
        purchaseOrderMapper.insert(purchaseOrderPO);

        // 保存明细项
        if (purchaseOrder.getItems() != null && !purchaseOrder.getItems().isEmpty()) {
            List<PurchaseOrderItemPO> itemPOs = PurchaseOrderPoConvert.INSTANCE.purchaseOrderItemsToPOs(purchaseOrder);
            for (PurchaseOrderItemPO itemPO : itemPOs) {
                itemPO.setPurchaseOrderId(purchaseOrderPO.getId());
                purchaseOrderItemMapper.insert(itemPO);
            }
        }

        return findById(purchaseOrderPO.getId());
    }

    @Transactional
    @Override
    public void update(PurchaseOrder purchaseOrder) {
        PurchaseOrderPO purchaseOrderPO = PurchaseOrderPoConvert.INSTANCE.purchaseOrderToPO(purchaseOrder);
        purchaseOrderMapper.updateById(purchaseOrderPO);

        // 处理明细项：先删除旧的，再插入新的
        LambdaQueryWrapper<PurchaseOrderItemPO> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(PurchaseOrderItemPO::getPurchaseOrderId, purchaseOrderPO.getId());
        purchaseOrderItemMapper.delete(deleteWrapper);

        if (purchaseOrder.getItems() != null && !purchaseOrder.getItems().isEmpty()) {
            List<PurchaseOrderItemPO> itemPOs = PurchaseOrderPoConvert.INSTANCE.purchaseOrderItemsToPOs(purchaseOrder);
            for (PurchaseOrderItemPO itemPO : itemPOs) {
                itemPO.setId(null); // 清除ID，作为新记录插入
                itemPO.setPurchaseOrderId(purchaseOrderPO.getId());
                purchaseOrderItemMapper.insert(itemPO);
            }
        }
    }

    @Transactional
    @Override
    public void deleteById(Long id) {
        purchaseOrderMapper.deleteById(id);
        LambdaQueryWrapper<PurchaseOrderItemPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PurchaseOrderItemPO::getPurchaseOrderId, id);
        purchaseOrderItemMapper.delete(wrapper);
    }

    @Override
    public PurchaseOrder findById(Long id) {
        LambdaQueryWrapper<PurchaseOrderPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PurchaseOrderPO::getId, id);
        wrapper.eq(PurchaseOrderPO::getTenantId, TenantContextHolder.getTenantId());
        PurchaseOrderPO purchaseOrderPO = purchaseOrderMapper.selectOne(wrapper);
        if (purchaseOrderPO == null) {
            return null;
        }
        List<PurchaseOrderItemPO> itemPOs = purchaseOrderItemMapper.selectByPurchaseOrderId(id);
        return PurchaseOrderPoConvert.INSTANCE.purchaseOrderPOToEntity(purchaseOrderPO, itemPOs);
    }

    @Override
    public List<PurchaseOrder> findBySupplierId(Long supplierId) {
        LambdaQueryWrapper<PurchaseOrderPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PurchaseOrderPO::getSupplierId, supplierId);
        wrapper.eq(PurchaseOrderPO::getTenantId, TenantContextHolder.getTenantId());
        List<PurchaseOrderPO> purchaseOrderPOs = purchaseOrderMapper.selectList(wrapper);
        return purchaseOrderPOs.stream().map(po -> findById(po.getId())).toList();
    }

    @Override
    public List<PurchaseOrder> findByStatus(Integer status) {
        LambdaQueryWrapper<PurchaseOrderPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PurchaseOrderPO::getStatus, status);
        wrapper.eq(PurchaseOrderPO::getTenantId, TenantContextHolder.getTenantId());
        List<PurchaseOrderPO> purchaseOrderPOs = purchaseOrderMapper.selectList(wrapper);
        return purchaseOrderPOs.stream().map(po -> findById(po.getId())).toList();
    }

    @Override
    public List<PurchaseOrder> findByTenantId(Long tenantId) {
        LambdaQueryWrapper<PurchaseOrderPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PurchaseOrderPO::getTenantId, tenantId);
        List<PurchaseOrderPO> purchaseOrderPOs = purchaseOrderMapper.selectList(wrapper);
        return purchaseOrderPOs.stream().map(po -> findById(po.getId())).toList();
    }

    @Override
    public List<PurchaseOrder> findAll() {
        LambdaQueryWrapper<PurchaseOrderPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PurchaseOrderPO::getTenantId, TenantContextHolder.getTenantId());
        List<PurchaseOrderPO> purchaseOrderPOs = purchaseOrderMapper.selectList(wrapper);
        return purchaseOrderPOs.stream().map(po -> findById(po.getId())).toList();
    }

    @Override
    public PurchaseOrder findByOrderNo(String orderNo) {
        LambdaQueryWrapper<PurchaseOrderPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PurchaseOrderPO::getOrderNo, orderNo);
        wrapper.eq(PurchaseOrderPO::getTenantId, TenantContextHolder.getTenantId());
        PurchaseOrderPO purchaseOrderPO = purchaseOrderMapper.selectOne(wrapper);
        if (purchaseOrderPO == null) {
            return null;
        }
        List<PurchaseOrderItemPO> itemPOs = purchaseOrderItemMapper.selectByPurchaseOrderId(purchaseOrderPO.getId());
        return PurchaseOrderPoConvert.INSTANCE.purchaseOrderPOToEntity(purchaseOrderPO, itemPOs);
    }

    @Override
    public IPage<PurchaseOrder> pageQuery(PurchaseOrderPageQueryReqDTO queryReqDTO) {
        // 创建分页对象
        Page<PurchaseOrderPO> page = new Page<>(queryReqDTO.getPageNum(), queryReqDTO.getPageSize());

        // 构建查询条件
        LambdaQueryWrapper<PurchaseOrderPO> wrapper = new LambdaQueryWrapper<>();

        // 订单号模糊查询
        if (StringUtils.hasText(queryReqDTO.getOrderNo())) {
            wrapper.like(PurchaseOrderPO::getOrderNo, queryReqDTO.getOrderNo());
        }

        // 供应商ID精确匹配
        if (queryReqDTO.getSupplierId() != null) {
            wrapper.eq(PurchaseOrderPO::getSupplierId, queryReqDTO.getSupplierId());
        }

        // 订单状态精确匹配
        if (queryReqDTO.getStatus() != null) {
            wrapper.eq(PurchaseOrderPO::getStatus, queryReqDTO.getStatus());
        }

        // 租户隔离
        wrapper.eq(PurchaseOrderPO::getTenantId, TenantContextHolder.getTenantId());

        // 应用排序
        applySorting(wrapper, queryReqDTO.getOrderBy(), queryReqDTO.getOrderDirection());

        // 执行分页查询
        IPage<PurchaseOrderPO> poPage = purchaseOrderMapper.selectPage(page, wrapper);

        // 在基础设施层完成 PO -> Entity 转换，返回领域对象
        return poPage.convert(po -> {
            List<PurchaseOrderItemPO> itemPOs = purchaseOrderItemMapper.selectByPurchaseOrderId(po.getId());
            return PurchaseOrderPoConvert.INSTANCE.purchaseOrderPOToEntity(po, itemPOs);
        });
    }

    /**
     * 应用排序条件
     *
     * @param wrapper        查询包装器
     * @param orderBy        排序字段
     * @param orderDirection 排序方向
     */
    private void applySorting(LambdaQueryWrapper<PurchaseOrderPO> wrapper, String orderBy, String orderDirection) {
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
                    wrapper.orderByAsc(PurchaseOrderPO::getCreateTime);
                } else {
                    wrapper.orderByDesc(PurchaseOrderPO::getCreateTime);
                }
                break;
            case "updateTime":
                if (isAsc) {
                    wrapper.orderByAsc(PurchaseOrderPO::getUpdateTime);
                } else {
                    wrapper.orderByDesc(PurchaseOrderPO::getUpdateTime);
                }
                break;
            case "purchaseDate":
                if (isAsc) {
                    wrapper.orderByAsc(PurchaseOrderPO::getPurchaseDate);
                } else {
                    wrapper.orderByDesc(PurchaseOrderPO::getPurchaseDate);
                }
                break;
            case "totalAmount":
                if (isAsc) {
                    wrapper.orderByAsc(PurchaseOrderPO::getTotalAmount);
                } else {
                    wrapper.orderByDesc(PurchaseOrderPO::getTotalAmount);
                }
                break;
            default:
                wrapper.orderByDesc(PurchaseOrderPO::getCreateTime);
                break;
        }
    }

    @Override
    public Map<String, Long> countOrderStatusByApplyId(Long applyId) {
        String sql = "SELECT " +
                "COUNT(*) as total_count, " +
                "SUM(CASE WHEN status IN (2, 4) THEN 1 ELSE 0 END) as audited_count, " +
                "SUM(CASE WHEN status = 3 THEN 1 ELSE 0 END) as rejected_count " +
                "FROM purchase_order " +
                "WHERE source_apply_id = ? AND deleted = 0";

        Map<String, Object> result = jdbcTemplate.queryForMap(sql, applyId);

        Map<String, Long> stats = new HashMap<>();
        stats.put("totalCount", ((Number) result.get("total_count")).longValue());
        stats.put("auditedCount", ((Number) result.get("audited_count")).longValue());
        stats.put("rejectedCount", ((Number) result.get("rejected_count")).longValue());

        return stats;
    }
}
