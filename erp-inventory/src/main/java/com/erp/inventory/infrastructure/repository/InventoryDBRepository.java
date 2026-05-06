package com.erp.inventory.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.common.tenant.TenantContextHolder;
import com.erp.inventory.domain.dto.req.InventoryPageQueryReqDTO;
import com.erp.inventory.domain.entity.Inventory;
import com.erp.inventory.domain.repository.InventoryRepository;
import com.erp.inventory.infrastructure.convert.InventoryPoConvert;
import com.erp.inventory.infrastructure.mapper.InventoryMapper;
import com.erp.inventory.infrastructure.po.InventoryPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 库存仓储实现
 * <p>基于MyBatis-Plus实现库存数据的持久化操作</p>
 */
@Repository
@RequiredArgsConstructor
public class InventoryDBRepository implements InventoryRepository {

    private final InventoryMapper inventoryMapper;

    @Transactional
    @Override
    public Inventory save(Inventory inventory) {
        InventoryPO inventoryPO = InventoryPoConvert.INSTANCE.inventoryToPO(inventory);
        if (inventoryPO.getId() == null) {
            inventoryMapper.insert(inventoryPO);
        } else {
            inventoryMapper.updateById(inventoryPO);
        }
        return findById(inventoryPO.getId());
    }

    @Transactional
    @Override
    public void update(Inventory inventory) {
        InventoryPO inventoryPO = InventoryPoConvert.INSTANCE.inventoryToPO(inventory);
        inventoryMapper.updateById(inventoryPO);
    }

    @Transactional
    @Override
    public void deleteById(Long id) {
        inventoryMapper.deleteById(id);
    }

    @Override
    public Inventory findById(Long id) {
        LambdaQueryWrapper<InventoryPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InventoryPO::getId, id);
        wrapper.eq(InventoryPO::getTenantId, TenantContextHolder.getTenantId());
        InventoryPO inventoryPO = inventoryMapper.selectOne(wrapper);
        if (inventoryPO == null) {
            return null;
        }
        return InventoryPoConvert.INSTANCE.inventoryPOToEntity(inventoryPO);
    }

    @Override
    public Inventory findByMaterialIdAndWarehouseId(Long materialId, Long warehouseId) {
        LambdaQueryWrapper<InventoryPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InventoryPO::getMaterialId, materialId);
        wrapper.eq(InventoryPO::getWarehouseId, warehouseId);
        wrapper.eq(InventoryPO::getTenantId, TenantContextHolder.getTenantId());
        InventoryPO inventoryPO = inventoryMapper.selectOne(wrapper);
        if (inventoryPO == null) {
            return null;
        }
        return InventoryPoConvert.INSTANCE.inventoryPOToEntity(inventoryPO);
    }

    @Override
    public List<Inventory> findByMaterialId(Long materialId) {
        LambdaQueryWrapper<InventoryPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InventoryPO::getMaterialId, materialId);
        wrapper.eq(InventoryPO::getTenantId, TenantContextHolder.getTenantId());
        List<InventoryPO> inventoryPOs = inventoryMapper.selectList(wrapper);
        return inventoryPOs.stream().map(InventoryPoConvert.INSTANCE::inventoryPOToEntity).toList();
    }

    @Override
    public List<Inventory> findByWarehouseId(Long warehouseId) {
        LambdaQueryWrapper<InventoryPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InventoryPO::getWarehouseId, warehouseId);
        wrapper.eq(InventoryPO::getTenantId, TenantContextHolder.getTenantId());
        List<InventoryPO> inventoryPOs = inventoryMapper.selectList(wrapper);
        return inventoryPOs.stream().map(InventoryPoConvert.INSTANCE::inventoryPOToEntity).toList();
    }

    @Override
    public List<Inventory> findByTenantId(Long tenantId) {
        LambdaQueryWrapper<InventoryPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InventoryPO::getTenantId, tenantId);
        List<InventoryPO> inventoryPOs = inventoryMapper.selectList(wrapper);
        return inventoryPOs.stream().map(InventoryPoConvert.INSTANCE::inventoryPOToEntity).toList();
    }

    @Override
    public List<Inventory> findAll() {
        LambdaQueryWrapper<InventoryPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InventoryPO::getTenantId, TenantContextHolder.getTenantId());
        List<InventoryPO> inventoryPOs = inventoryMapper.selectList(wrapper);
        return inventoryPOs.stream().map(InventoryPoConvert.INSTANCE::inventoryPOToEntity).toList();
    }

    @Override
    public IPage<Inventory> pageQuery(InventoryPageQueryReqDTO queryReqDTO) {
        // 构建分页对象
        Page<InventoryPO> page = new Page<>(queryReqDTO.getPageNum(), queryReqDTO.getPageSize());

        // 构建查询条件
        LambdaQueryWrapper<InventoryPO> wrapper = new LambdaQueryWrapper<>();

        // 物料ID精确匹配
        if (queryReqDTO.getMaterialId() != null) {
            wrapper.eq(InventoryPO::getMaterialId, queryReqDTO.getMaterialId());
        }

        // 仓库ID精确匹配
        if (queryReqDTO.getWarehouseId() != null) {
            wrapper.eq(InventoryPO::getWarehouseId, queryReqDTO.getWarehouseId());
        }

        // 库存状态精确匹配
        if (queryReqDTO.getStockStatus() != null) {
            wrapper.eq(InventoryPO::getInventoryStatus, queryReqDTO.getStockStatus());
        }

        // 批次号模糊查询
        if (StringUtils.hasText(queryReqDTO.getBatchNo())) {
            wrapper.like(InventoryPO::getBatchNo, queryReqDTO.getBatchNo());
        }

        // 租户隔离
        wrapper.eq(InventoryPO::getTenantId, TenantContextHolder.getTenantId());

        // 应用排序
        applySorting(wrapper, queryReqDTO.getOrderBy(), queryReqDTO.getOrderDirection());

        // 执行分页查询
        IPage<InventoryPO> poPage = inventoryMapper.selectPage(page, wrapper);

        // 转换为领域实体分页对象
        Page<Inventory> inventoryPage = new Page<>(poPage.getCurrent(), poPage.getSize(), poPage.getTotal());
        List<Inventory> inventoryList = poPage.getRecords().stream()
                .map(InventoryPoConvert.INSTANCE::inventoryPOToEntity)
                .collect(Collectors.toList());
        inventoryPage.setRecords(inventoryList);

        return inventoryPage;
    }

    @Override
    public List<Inventory> findByWarehouseIdAndMaterialKeyword(Long warehouseId, String materialKeyword) {
        LambdaQueryWrapper<InventoryPO> wrapper = new LambdaQueryWrapper<>();

        // 仓库ID精确匹配
        wrapper.eq(InventoryPO::getWarehouseId, warehouseId);

        // 物料关键字模糊查询（编码或名称）
        if (StringUtils.hasText(materialKeyword)) {
            wrapper.and(w -> w.like(InventoryPO::getMaterialCode, materialKeyword)
                    .or()
                    .like(InventoryPO::getMaterialName, materialKeyword));
        }

        // 租户隔离
        wrapper.eq(InventoryPO::getTenantId, TenantContextHolder.getTenantId());

        // 按创建时间倒序
        wrapper.orderByDesc(InventoryPO::getCreateTime);

        List<InventoryPO> inventoryPOs = inventoryMapper.selectList(wrapper);
        return inventoryPOs.stream()
                .map(InventoryPoConvert.INSTANCE::inventoryPOToEntity)
                .collect(Collectors.toList());
    }

    /**
     * 应用排序条件
     *
     * @param wrapper        查询包装器
     * @param orderBy        排序字段
     * @param orderDirection 排序方向
     */
    private void applySorting(LambdaQueryWrapper<InventoryPO> wrapper, String orderBy, String orderDirection) {
        // 如果前端未指定排序，默认按仓库ID升序 + 更新时间倒序
        if (!StringUtils.hasText(orderBy)) {
            wrapper.orderByAsc(InventoryPO::getWarehouseId)
                    .orderByDesc(InventoryPO::getUpdateTime);
            return;
        }

        if (!StringUtils.hasText(orderDirection)) {
            orderDirection = "DESC";
        }

        // 根据排序字段应用排序
        boolean isAsc = "ASC".equalsIgnoreCase(orderDirection);
        switch (orderBy) {
            case "createTime":
                if (isAsc) {
                    wrapper.orderByAsc(InventoryPO::getCreateTime);
                } else {
                    wrapper.orderByDesc(InventoryPO::getCreateTime);
                }
                break;
            case "updateTime":
                if (isAsc) {
                    wrapper.orderByAsc(InventoryPO::getUpdateTime);
                } else {
                    wrapper.orderByDesc(InventoryPO::getUpdateTime);
                }
                break;
            case "currentQuantity":
                if (isAsc) {
                    wrapper.orderByAsc(InventoryPO::getCurrentQuantity);
                } else {
                    wrapper.orderByDesc(InventoryPO::getCurrentQuantity);
                }
                break;
            default:
                wrapper.orderByDesc(InventoryPO::getCreateTime);
                break;
        }
    }
}
