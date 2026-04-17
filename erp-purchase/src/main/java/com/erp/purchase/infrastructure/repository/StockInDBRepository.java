package com.erp.purchase.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.common.tenant.TenantContextHolder;
import com.erp.purchase.application.dto.req.StockInPageQueryReqDTO;
import com.erp.purchase.domain.entity.StockIn;
import com.erp.purchase.domain.repository.StockInRepository;
import com.erp.purchase.infrastructure.convert.StockInPoConvert;
import com.erp.purchase.infrastructure.mapper.StockInItemMapper;
import com.erp.purchase.infrastructure.mapper.StockInMapper;
import com.erp.purchase.infrastructure.po.StockInItemPO;
import com.erp.purchase.infrastructure.po.StockInPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 采购入库单仓储实现
 * <p>基于MyBatis-Plus实现采购入库单数据的持久化操作</p>
 *
 * @author ERP Team
 */
@Repository
@RequiredArgsConstructor
public class StockInDBRepository implements StockInRepository {

    private final StockInMapper stockInMapper;
    private final StockInItemMapper stockInItemMapper;

    @Transactional
    @Override
    public StockIn save(StockIn stockIn) {
        StockInPO stockInPO = StockInPoConvert.INSTANCE.stockInToPO(stockIn);
        stockInMapper.insert(stockInPO);

        // 保存明细项
        if (stockIn.getItems() != null && !stockIn.getItems().isEmpty()) {
            List<StockInItemPO> itemPOs = StockInPoConvert.INSTANCE.stockInItemsToPOs(stockIn);
            for (StockInItemPO itemPO : itemPOs) {
                itemPO.setStockInId(stockInPO.getId());
                stockInItemMapper.insert(itemPO);
            }
        }

        return findById(stockInPO.getId());
    }

    @Transactional
    @Override
    public void update(StockIn stockIn) {
        StockInPO stockInPO = StockInPoConvert.INSTANCE.stockInToPO(stockIn);
        stockInMapper.updateById(stockInPO);

        // 处理明细项：先删除旧的，再插入新的
        LambdaQueryWrapper<StockInItemPO> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(StockInItemPO::getStockInId, stockInPO.getId());
        stockInItemMapper.delete(deleteWrapper);

        if (stockIn.getItems() != null && !stockIn.getItems().isEmpty()) {
            List<StockInItemPO> itemPOs = StockInPoConvert.INSTANCE.stockInItemsToPOs(stockIn);
            for (StockInItemPO itemPO : itemPOs) {
                itemPO.setId(null); // 清除ID，作为新记录插入
                itemPO.setStockInId(stockInPO.getId());
                stockInItemMapper.insert(itemPO);
            }
        }
    }

    @Transactional
    @Override
    public void deleteById(Long id) {
        stockInMapper.deleteById(id);
        LambdaQueryWrapper<StockInItemPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StockInItemPO::getStockInId, id);
        stockInItemMapper.delete(wrapper);
    }

    @Override
    public StockIn findById(Long id) {
        LambdaQueryWrapper<StockInPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StockInPO::getId, id);
        wrapper.eq(StockInPO::getTenantId, TenantContextHolder.getTenantId());
        StockInPO stockInPO = stockInMapper.selectOne(wrapper);
        if (stockInPO == null) {
            return null;
        }
        List<StockInItemPO> itemPOs = stockInItemMapper.selectByStockInId(id);
        return StockInPoConvert.INSTANCE.stockInPOToEntity(stockInPO, itemPOs);
    }

    @Override
    public List<StockIn> findByPurchaseOrderId(Long purchaseOrderId) {
        LambdaQueryWrapper<StockInPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StockInPO::getPurchaseOrderId, purchaseOrderId);
        wrapper.eq(StockInPO::getTenantId, TenantContextHolder.getTenantId());
        List<StockInPO> stockInPOs = stockInMapper.selectList(wrapper);
        return stockInPOs.stream().map(po -> findById(po.getId())).toList();
    }

    @Override
    public List<StockIn> findBySupplierId(Long supplierId) {
        LambdaQueryWrapper<StockInPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StockInPO::getSupplierId, supplierId);
        wrapper.eq(StockInPO::getTenantId, TenantContextHolder.getTenantId());
        List<StockInPO> stockInPOs = stockInMapper.selectList(wrapper);
        return stockInPOs.stream().map(po -> findById(po.getId())).toList();
    }

    @Override
    public List<StockIn> findByStatus(Integer status) {
        LambdaQueryWrapper<StockInPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StockInPO::getStatus, status);
        wrapper.eq(StockInPO::getTenantId, TenantContextHolder.getTenantId());
        List<StockInPO> stockInPOs = stockInMapper.selectList(wrapper);
        return stockInPOs.stream().map(po -> findById(po.getId())).toList();
    }

    @Override
    public List<StockIn> findByWarehouseId(Long warehouseId) {
        LambdaQueryWrapper<StockInPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StockInPO::getWarehouseId, warehouseId);
        wrapper.eq(StockInPO::getTenantId, TenantContextHolder.getTenantId());
        List<StockInPO> stockInPOs = stockInMapper.selectList(wrapper);
        return stockInPOs.stream().map(po -> findById(po.getId())).toList();
    }

    @Override
    public List<StockIn> findAll() {
        LambdaQueryWrapper<StockInPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StockInPO::getTenantId, TenantContextHolder.getTenantId());
        List<StockInPO> stockInPOs = stockInMapper.selectList(wrapper);
        return stockInPOs.stream().map(po -> findById(po.getId())).toList();
    }

    @Override
    public IPage<StockInPO> pageQuery(StockInPageQueryReqDTO queryReqDTO) {
        // 创建分页对象
        Page<StockInPO> page = new Page<>(queryReqDTO.getPageNum(), queryReqDTO.getPageSize());

        // 构建查询条件
        LambdaQueryWrapper<StockInPO> wrapper = new LambdaQueryWrapper<>();

        // 入库单号模糊查询
        if (StringUtils.hasText(queryReqDTO.getStockInNo())) {
            wrapper.like(StockInPO::getStockInNo, queryReqDTO.getStockInNo());
        }

        // 供应商ID精确匹配
        if (queryReqDTO.getSupplierId() != null) {
            wrapper.eq(StockInPO::getSupplierId, queryReqDTO.getSupplierId());
        }

        // 采购订单ID精确匹配
        if (queryReqDTO.getPurchaseOrderId() != null) {
            wrapper.eq(StockInPO::getPurchaseOrderId, queryReqDTO.getPurchaseOrderId());
        }

        // 仓库ID精确匹配
        if (queryReqDTO.getWarehouseId() != null) {
            wrapper.eq(StockInPO::getWarehouseId, queryReqDTO.getWarehouseId());
        }

        // 状态精确匹配
        if (queryReqDTO.getStatus() != null) {
            wrapper.eq(StockInPO::getStatus, queryReqDTO.getStatus());
        }

        // 租户隔离
        wrapper.eq(StockInPO::getTenantId, TenantContextHolder.getTenantId());

        // 应用排序
        applySorting(wrapper, queryReqDTO.getOrderBy(), queryReqDTO.getOrderDirection());

        // 执行分页查询并返回PO分页结果
        return stockInMapper.selectPage(page, wrapper);
    }

    /**
     * 应用排序条件
     *
     * @param wrapper        查询包装器
     * @param orderBy        排序字段
     * @param orderDirection 排序方向
     */
    private void applySorting(LambdaQueryWrapper<StockInPO> wrapper, String orderBy, String orderDirection) {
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
                    wrapper.orderByAsc(StockInPO::getCreateTime);
                } else {
                    wrapper.orderByDesc(StockInPO::getCreateTime);
                }
                break;
            case "updateTime":
                if (isAsc) {
                    wrapper.orderByAsc(StockInPO::getUpdateTime);
                } else {
                    wrapper.orderByDesc(StockInPO::getUpdateTime);
                }
                break;
            case "stockInDate":
                if (isAsc) {
                    wrapper.orderByAsc(StockInPO::getStockInDate);
                } else {
                    wrapper.orderByDesc(StockInPO::getStockInDate);
                }
                break;
            case "totalAmount":
                if (isAsc) {
                    wrapper.orderByAsc(StockInPO::getTotalAmount);
                } else {
                    wrapper.orderByDesc(StockInPO::getTotalAmount);
                }
                break;
            default:
                wrapper.orderByDesc(StockInPO::getCreateTime);
                break;
        }
    }
}
