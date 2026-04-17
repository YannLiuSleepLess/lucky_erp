package com.erp.inventory.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.common.tenant.TenantContextHolder;
import com.erp.inventory.application.dto.req.InventoryCheckPageQueryReqDTO;
import com.erp.inventory.domain.entity.InventoryCheck;
import com.erp.inventory.domain.repository.InventoryCheckRepository;
import com.erp.inventory.infrastructure.convert.InventoryCheckPoConvert;
import com.erp.inventory.infrastructure.mapper.InventoryCheckItemMapper;
import com.erp.inventory.infrastructure.mapper.InventoryCheckMapper;
import com.erp.inventory.infrastructure.po.InventoryCheckItemPO;
import com.erp.inventory.infrastructure.po.InventoryCheckPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 库存盘点仓储实现
 * <p>基于MyBatis-Plus实现库存盘点数据的持久化操作</p>
 */
@Repository
@RequiredArgsConstructor
public class InventoryCheckDBRepository implements InventoryCheckRepository {

    private final InventoryCheckMapper inventoryCheckMapper;
    private final InventoryCheckItemMapper inventoryCheckItemMapper;

    @Transactional
    @Override
    public InventoryCheck save(InventoryCheck inventoryCheck) {
        InventoryCheckPO inventoryCheckPO = InventoryCheckPoConvert.INSTANCE.inventoryCheckToPO(inventoryCheck);
        if (inventoryCheckPO.getId() == null) {
            inventoryCheckMapper.insert(inventoryCheckPO);
        } else {
            inventoryCheckMapper.updateById(inventoryCheckPO);
        }

        if (inventoryCheck.getItems() != null && !inventoryCheck.getItems().isEmpty()) {
            List<InventoryCheckItemPO> itemPOs = InventoryCheckPoConvert.INSTANCE.inventoryCheckItemsToPOs(inventoryCheck);
            for (InventoryCheckItemPO itemPO : itemPOs) {
                itemPO.setInventoryCheckId(inventoryCheckPO.getId());
                if (itemPO.getId() == null) {
                    inventoryCheckItemMapper.insert(itemPO);
                } else {
                    inventoryCheckItemMapper.updateById(itemPO);
                }
            }
        }

        return findById(inventoryCheckPO.getId());
    }

    @Transactional
    @Override
    public void update(InventoryCheck inventoryCheck) {
        InventoryCheckPO inventoryCheckPO = InventoryCheckPoConvert.INSTANCE.inventoryCheckToPO(inventoryCheck);
        inventoryCheckMapper.updateById(inventoryCheckPO);

        if (inventoryCheck.getItems() != null && !inventoryCheck.getItems().isEmpty()) {
            List<InventoryCheckItemPO> itemPOs = InventoryCheckPoConvert.INSTANCE.inventoryCheckItemsToPOs(inventoryCheck);
            for (InventoryCheckItemPO itemPO : itemPOs) {
                itemPO.setInventoryCheckId(inventoryCheckPO.getId());
                if (itemPO.getId() == null) {
                    inventoryCheckItemMapper.insert(itemPO);
                } else {
                    inventoryCheckItemMapper.updateById(itemPO);
                }
            }
        }
    }

    @Transactional
    @Override
    public void deleteById(Long id) {
        inventoryCheckMapper.deleteById(id);
        LambdaQueryWrapper<InventoryCheckItemPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InventoryCheckItemPO::getInventoryCheckId, id);
        inventoryCheckItemMapper.delete(wrapper);
    }

    @Override
    public InventoryCheck findById(Long id) {
        LambdaQueryWrapper<InventoryCheckPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InventoryCheckPO::getId, id);
        wrapper.eq(InventoryCheckPO::getTenantId, TenantContextHolder.getTenantId());
        InventoryCheckPO inventoryCheckPO = inventoryCheckMapper.selectOne(wrapper);
        if (inventoryCheckPO == null) {
            return null;
        }
        List<InventoryCheckItemPO> itemPOs = inventoryCheckItemMapper.selectByInventoryCheckId(id);
        return InventoryCheckPoConvert.INSTANCE.inventoryCheckPOToEntity(inventoryCheckPO, itemPOs);
    }

    @Override
    public List<InventoryCheck> findByWarehouseId(Long warehouseId) {
        LambdaQueryWrapper<InventoryCheckPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InventoryCheckPO::getWarehouseId, warehouseId);
        wrapper.eq(InventoryCheckPO::getTenantId, TenantContextHolder.getTenantId());
        List<InventoryCheckPO> inventoryCheckPOs = inventoryCheckMapper.selectList(wrapper);
        return inventoryCheckPOs.stream().map(po -> findById(po.getId())).toList();
    }

    @Override
    public List<InventoryCheck> findByStatus(Integer status) {
        LambdaQueryWrapper<InventoryCheckPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InventoryCheckPO::getStatus, status);
        wrapper.eq(InventoryCheckPO::getTenantId, TenantContextHolder.getTenantId());
        List<InventoryCheckPO> inventoryCheckPOs = inventoryCheckMapper.selectList(wrapper);
        return inventoryCheckPOs.stream().map(po -> findById(po.getId())).toList();
    }

    @Override
    public List<InventoryCheck> findByTenantId(Long tenantId) {
        LambdaQueryWrapper<InventoryCheckPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InventoryCheckPO::getTenantId, tenantId);
        List<InventoryCheckPO> inventoryCheckPOs = inventoryCheckMapper.selectList(wrapper);
        return inventoryCheckPOs.stream().map(po -> findById(po.getId())).toList();
    }

    @Override
    public List<InventoryCheck> findAll() {
        LambdaQueryWrapper<InventoryCheckPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InventoryCheckPO::getTenantId, TenantContextHolder.getTenantId());
        List<InventoryCheckPO> inventoryCheckPOs = inventoryCheckMapper.selectList(wrapper);
        return inventoryCheckPOs.stream().map(po -> findById(po.getId())).toList();
    }

    @Override
    public IPage<InventoryCheck> pageQuery(InventoryCheckPageQueryReqDTO queryReqDTO) {
        // 构建分页对象
        Page<InventoryCheckPO> page = new Page<>(queryReqDTO.getPageNum(), queryReqDTO.getPageSize());

        // 构建查询条件
        LambdaQueryWrapper<InventoryCheckPO> wrapper = new LambdaQueryWrapper<>();

        // 盘点单号模糊查询
        if (StringUtils.hasText(queryReqDTO.getCheckNo())) {
            wrapper.like(InventoryCheckPO::getCheckNo, queryReqDTO.getCheckNo());
        }

        // 仓库ID精确匹配
        if (queryReqDTO.getWarehouseId() != null) {
            wrapper.eq(InventoryCheckPO::getWarehouseId, queryReqDTO.getWarehouseId());
        }

        // 状态精确匹配
        if (queryReqDTO.getStatus() != null) {
            wrapper.eq(InventoryCheckPO::getStatus, queryReqDTO.getStatus());
        }

        // 盘点日期范围查询
        if (queryReqDTO.getStartDate() != null) {
            wrapper.ge(InventoryCheckPO::getCheckDate, queryReqDTO.getStartDate());
        }
        if (queryReqDTO.getEndDate() != null) {
            wrapper.le(InventoryCheckPO::getCheckDate, queryReqDTO.getEndDate());
        }

        // 租户隔离
        wrapper.eq(InventoryCheckPO::getTenantId, TenantContextHolder.getTenantId());

        // 应用排序
        applySorting(wrapper, queryReqDTO.getOrderBy(), queryReqDTO.getOrderDirection());

        // 执行分页查询
        IPage<InventoryCheckPO> poPage = inventoryCheckMapper.selectPage(page, wrapper);

        // 转换为领域实体分页对象
        Page<InventoryCheck> inventoryCheckPage = new Page<>(poPage.getCurrent(), poPage.getSize(), poPage.getTotal());
        List<InventoryCheck> inventoryCheckList = poPage.getRecords().stream()
                .map(po -> InventoryCheckPoConvert.INSTANCE.inventoryCheckPOToEntity(po,
                        inventoryCheckItemMapper.selectByInventoryCheckId(po.getId())))
                .collect(Collectors.toList());
        inventoryCheckPage.setRecords(inventoryCheckList);

        return inventoryCheckPage;
    }

    /**
     * 应用排序条件
     *
     * @param wrapper        查询包装器
     * @param orderBy        排序字段
     * @param orderDirection 排序方向
     */
    private void applySorting(LambdaQueryWrapper<InventoryCheckPO> wrapper, String orderBy, String orderDirection) {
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
                    wrapper.orderByAsc(InventoryCheckPO::getCreateTime);
                    break;
                case "checkDate":
                    wrapper.orderByAsc(InventoryCheckPO::getCheckDate);
                    break;
                case "checkNo":
                    wrapper.orderByAsc(InventoryCheckPO::getCheckNo);
                    break;
                default:
                    wrapper.orderByAsc(InventoryCheckPO::getCreateTime);
                    break;
            }
        } else {
            switch (orderBy) {
                case "createTime":
                    wrapper.orderByDesc(InventoryCheckPO::getCreateTime);
                    break;
                case "checkDate":
                    wrapper.orderByDesc(InventoryCheckPO::getCheckDate);
                    break;
                case "checkNo":
                    wrapper.orderByDesc(InventoryCheckPO::getCheckNo);
                    break;
                default:
                    wrapper.orderByDesc(InventoryCheckPO::getCreateTime);
                    break;
            }
        }
    }
}
