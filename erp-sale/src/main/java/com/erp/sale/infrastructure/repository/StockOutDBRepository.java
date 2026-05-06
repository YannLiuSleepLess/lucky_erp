package com.erp.sale.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.common.tenant.TenantContextHolder;
import com.erp.sale.domain.dto.req.StockOutPageQueryReqDTO;
import com.erp.sale.domain.entity.StockOut;
import com.erp.sale.domain.repository.StockOutRepository;
import com.erp.sale.infrastructure.convert.StockOutConvert;
import com.erp.sale.infrastructure.mapper.StockOutItemMapper;
import com.erp.sale.infrastructure.mapper.StockOutMapper;
import com.erp.sale.infrastructure.po.StockOutItemPO;
import com.erp.sale.infrastructure.po.StockOutPO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 销售出库单仓储实现
 * <p>基于MyBatis-Plus实现销售出库单数据的持久化操作</p>
 *
 * @author ERP Team
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class StockOutDBRepository implements StockOutRepository {

    private final StockOutMapper stockOutMapper;
    private final StockOutItemMapper stockOutItemMapper;

    @Transactional
    @Override
    public StockOut save(StockOut stockOut) {
        StockOutPO stockOutPO = StockOutConvert.INSTANCE.stockOutToPO(stockOut);
        if (stockOutPO.getId() == null) {
            stockOutMapper.insert(stockOutPO);
        } else {
            stockOutMapper.updateById(stockOutPO);
        }

        if (stockOut.getItems() != null && !stockOut.getItems().isEmpty()) {
            List<StockOutItemPO> itemPOs = StockOutConvert.INSTANCE.stockOutItemsToPOs(stockOut);
            for (StockOutItemPO itemPO : itemPOs) {
                itemPO.setStockOutId(stockOutPO.getId());
                if (itemPO.getId() == null) {
                    stockOutItemMapper.insert(itemPO);
                } else {
                    stockOutItemMapper.updateById(itemPO);
                }
            }
        }

        return findById(stockOutPO.getId());
    }

    @Transactional
    @Override
    public void deleteById(Long id) {
        stockOutMapper.deleteById(id);
        LambdaQueryWrapper<StockOutItemPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StockOutItemPO::getStockOutId, id);
        stockOutItemMapper.delete(wrapper);
    }

    @Override
    public StockOut findById(Long id) {
        StockOutPO stockOutPO = stockOutMapper.selectById(id);
        if (stockOutPO == null) {
            return null;
        }
        List<StockOutItemPO> itemPOs = stockOutItemMapper.selectByStockOutId(id);
        return StockOutConvert.INSTANCE.stockOutPOToEntity(stockOutPO, itemPOs);
    }

    @Override
    public List<StockOut> findByCustomerId(Long customerId) {
        LambdaQueryWrapper<StockOutPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StockOutPO::getCustomerId, customerId);
        List<StockOutPO> stockOutPOs = stockOutMapper.selectList(wrapper);
        return stockOutPOs.stream().map(po -> findById(po.getId())).toList();
    }

    @Override
    public List<StockOut> findBySaleOrderId(Long saleOrderId) {
        LambdaQueryWrapper<StockOutPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StockOutPO::getSaleOrderId, saleOrderId);
        List<StockOutPO> stockOutPOs = stockOutMapper.selectList(wrapper);
        return stockOutPOs.stream().map(po -> findById(po.getId())).toList();
    }

    @Override
    public List<StockOut> findByStatus(Integer status) {
        LambdaQueryWrapper<StockOutPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StockOutPO::getStatus, status);
        List<StockOutPO> stockOutPOs = stockOutMapper.selectList(wrapper);
        return stockOutPOs.stream().map(po -> findById(po.getId())).toList();
    }

    @Override
    public List<StockOut> findByTenantId(Long tenantId) {
        LambdaQueryWrapper<StockOutPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StockOutPO::getTenantId, tenantId);
        List<StockOutPO> stockOutPOs = stockOutMapper.selectList(wrapper);
        return stockOutPOs.stream().map(po -> findById(po.getId())).toList();
    }

    @Override
    public IPage<StockOut> pageQuery(StockOutPageQueryReqDTO queryReqDTO) {
        // 创建分页对象
        Page<StockOutPO> page = new Page<>(queryReqDTO.getPageNum(), queryReqDTO.getPageSize());

        // 构建查询条件
        LambdaQueryWrapper<StockOutPO> wrapper = new LambdaQueryWrapper<>();

        // 出库单编号模糊查询
        if (StringUtils.hasText(queryReqDTO.getStockOutNo())) {
            wrapper.like(StockOutPO::getStockOutNo, queryReqDTO.getStockOutNo());
        }

        // 客户ID精确匹配
        if (queryReqDTO.getCustomerId() != null) {
            wrapper.eq(StockOutPO::getCustomerId, queryReqDTO.getCustomerId());
        }

        // 销售订单ID精确匹配
        if (queryReqDTO.getSaleOrderId() != null) {
            wrapper.eq(StockOutPO::getSaleOrderId, queryReqDTO.getSaleOrderId());
        }

        // 仓库ID精确匹配
        if (queryReqDTO.getWarehouseId() != null) {
            wrapper.eq(StockOutPO::getWarehouseId, queryReqDTO.getWarehouseId());
        }

        // 状态精确匹配
        if (queryReqDTO.getStatus() != null) {
            wrapper.eq(StockOutPO::getStatus, queryReqDTO.getStatus());
        }

        // 租户隔离
        wrapper.eq(StockOutPO::getTenantId, TenantContextHolder.getTenantId());

        // 应用排序
        applySorting(wrapper, queryReqDTO.getOrderBy(), queryReqDTO.getOrderDirection());

        // 执行分页查询
        IPage<StockOutPO> poPage = stockOutMapper.selectPage(page, wrapper);

        // 转换为领域实体分页对象
        Page<StockOut> stockOutPage = new Page<>(poPage.getCurrent(), poPage.getSize(), poPage.getTotal());
        List<StockOut> stockOutList = poPage.getRecords().stream()
                .map(po -> findById(po.getId()))
                .toList();
        stockOutPage.setRecords(stockOutList);

        return stockOutPage;
    }

    /**
     * 应用排序条件
     *
     * @param wrapper        查询包装器
     * @param orderBy        排序字段
     * @param orderDirection 排序方向
     */
    private void applySorting(LambdaQueryWrapper<StockOutPO> wrapper, String orderBy, String orderDirection) {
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
                    wrapper.orderByAsc(StockOutPO::getCreateTime);
                } else {
                    wrapper.orderByDesc(StockOutPO::getCreateTime);
                }
                break;
            case "updateTime":
                if (isAsc) {
                    wrapper.orderByAsc(StockOutPO::getUpdateTime);
                } else {
                    wrapper.orderByDesc(StockOutPO::getUpdateTime);
                }
                break;
            case "stockOutDate":
                if (isAsc) {
                    wrapper.orderByAsc(StockOutPO::getStockOutDate);
                } else {
                    wrapper.orderByDesc(StockOutPO::getStockOutDate);
                }
                break;
            case "totalAmount":
                if (isAsc) {
                    wrapper.orderByAsc(StockOutPO::getTotalAmount);
                } else {
                    wrapper.orderByDesc(StockOutPO::getTotalAmount);
                }
                break;
            default:
                wrapper.orderByDesc(StockOutPO::getCreateTime);
                break;
        }
    }

    @Transactional
    @Override
    public void updateStatusBySaleOrderId(Long saleOrderId, Integer status) {
        // 状态机保护：只允许从待出库状态更新为目标状态
        LambdaQueryWrapper<StockOutPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StockOutPO::getSaleOrderId, saleOrderId)
                .eq(StockOutPO::getStatus, com.erp.sale.constant.StockOutStatusConstant.STATUS_PENDING); // 只有待出库状态才能更新

        StockOutPO stockOutPO = new StockOutPO();
        stockOutPO.setStatus(status);

        int updatedCount = stockOutMapper.update(stockOutPO, wrapper);
        if (updatedCount == 0) {
            log.warn("销售出库单状态更新失败（可能已更新或状态不符）: saleOrderId={}, targetStatus={}", saleOrderId, status);
        }
    }

    @Transactional
    @Override
    public void updateStatusAndOutboundTimeBySaleOrderId(Long saleOrderId, Integer status, LocalDateTime outboundTime) {
        // 状态机保护：只允许从待出库状态更新为已完成状态
        LambdaQueryWrapper<StockOutPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StockOutPO::getSaleOrderId, saleOrderId)
                .eq(StockOutPO::getStatus, com.erp.sale.constant.StockOutStatusConstant.STATUS_PENDING); // 只有待出库状态才能更新

        StockOutPO stockOutPO = new StockOutPO();
        stockOutPO.setStatus(status);
        stockOutPO.setStockOutDate(outboundTime); // 回填出库时间

        int updatedCount = stockOutMapper.update(stockOutPO, wrapper);
        if (updatedCount == 0) {
            log.warn("销售出库单状态和出库时间更新失败（可能已更新或状态不符）: saleOrderId={}, targetStatus={}, outboundTime={}",
                    saleOrderId, status, outboundTime);
        }
    }
}
