package com.erp.basic.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.basic.domain.dto.req.WarehousePageQueryReqDTO;
import com.erp.basic.domain.entity.Warehouse;
import com.erp.basic.domain.repository.WarehouseRepository;
import com.erp.basic.infrastructure.convert.WarehousePoConvert;
import com.erp.basic.infrastructure.mapper.WarehouseMapper;
import com.erp.basic.infrastructure.po.WarehousePO;
import com.erp.common.tenant.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 仓库仓储实现
 * <p>基于MyBatis-Plus实现仓库数据的持久化操作</p>
 */
@Repository
@RequiredArgsConstructor
public class WarehouseDBRepository implements WarehouseRepository {

    private final WarehouseMapper warehouseMapper;

    @Override
    public void save(Warehouse warehouse) {
        WarehousePO warehousePO = WarehousePoConvert.INSTANCE.warehouseToPO(warehouse);
        warehouseMapper.insert(warehousePO);
    }

    @Override
    public void update(Warehouse warehouse) {
        WarehousePO warehousePO = WarehousePoConvert.INSTANCE.warehouseToPO(warehouse);
        warehouseMapper.updateById(warehousePO);
    }

    @Override
    public void deleteById(Long id) {
        warehouseMapper.deleteById(id);
    }

    @Override
    public Warehouse findById(Long id) {
        LambdaQueryWrapper<WarehousePO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WarehousePO::getId, id);
        wrapper.eq(WarehousePO::getTenantId, TenantContextHolder.getTenantId());
        WarehousePO warehousePO = warehouseMapper.selectOne(wrapper);
        if (warehousePO == null) {
            return null;
        }
        return WarehousePoConvert.INSTANCE.warehousePOToEntity(warehousePO);
    }

    @Override
    public List<Warehouse> findByStatus(Integer status) {
        LambdaQueryWrapper<WarehousePO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WarehousePO::getStatus, status);
        wrapper.eq(WarehousePO::getTenantId, TenantContextHolder.getTenantId());
        List<WarehousePO> poList = warehouseMapper.selectList(wrapper);
        return poList.stream()
                .map(WarehousePoConvert.INSTANCE::warehousePOToEntity)
                .collect(Collectors.toList());
    }

    @Override
    public List<Warehouse> findByManagerId(Long managerId) {
        LambdaQueryWrapper<WarehousePO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WarehousePO::getManager, managerId);
        wrapper.eq(WarehousePO::getTenantId, TenantContextHolder.getTenantId());
        List<WarehousePO> poList = warehouseMapper.selectList(wrapper);
        return poList.stream()
                .map(WarehousePoConvert.INSTANCE::warehousePOToEntity)
                .collect(Collectors.toList());
    }

    @Override
    public List<Warehouse> findByTenantId(Long tenantId) {
        LambdaQueryWrapper<WarehousePO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WarehousePO::getTenantId, tenantId);
        List<WarehousePO> poList = warehouseMapper.selectList(wrapper);
        return poList.stream()
                .map(WarehousePoConvert.INSTANCE::warehousePOToEntity)
                .collect(Collectors.toList());
    }

    @Override
    public List<Warehouse> findAll() {
        LambdaQueryWrapper<WarehousePO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WarehousePO::getTenantId, TenantContextHolder.getTenantId());
        List<WarehousePO> poList = warehouseMapper.selectList(wrapper);
        return poList.stream()
                .map(WarehousePoConvert.INSTANCE::warehousePOToEntity)
                .collect(Collectors.toList());
    }

    @Override
    public IPage<Warehouse> pageQuery(WarehousePageQueryReqDTO queryReqDTO) {
        // 创建分页对象
        Page<WarehousePO> page = new Page<>(queryReqDTO.getPageNum(), queryReqDTO.getPageSize());

        // 构建查询条件
        LambdaQueryWrapper<WarehousePO> wrapper = new LambdaQueryWrapper<>();

        // 仓库名称模糊查询
        if (StringUtils.hasText(queryReqDTO.getWarehouseName())) {
            wrapper.like(WarehousePO::getWarehouseName, queryReqDTO.getWarehouseName());
        }

        // 仓库编码模糊查询
        if (StringUtils.hasText(queryReqDTO.getWarehouseCode())) {
            wrapper.like(WarehousePO::getWarehouseCode, queryReqDTO.getWarehouseCode());
        }

        // 状态精确匹配
        if (queryReqDTO.getStatus() != null) {
            wrapper.eq(WarehousePO::getStatus, queryReqDTO.getStatus());
        }

        // 租户ID过滤（多租户隔离）
        wrapper.eq(WarehousePO::getTenantId, TenantContextHolder.getTenantId());

        // 应用排序
        applySorting(wrapper, queryReqDTO.getOrderBy(), queryReqDTO.getOrderDirection());

        // 执行分页查询
        IPage<WarehousePO> poPage = warehouseMapper.selectPage(page, wrapper);

        // 转换为领域实体分页对象
        Page<Warehouse> warehousePage = new Page<>(poPage.getCurrent(), poPage.getSize(), poPage.getTotal());
        List<Warehouse> warehouseList = poPage.getRecords().stream()
                .map(WarehousePoConvert.INSTANCE::warehousePOToEntity)
                .collect(Collectors.toList());
        warehousePage.setRecords(warehouseList);

        return warehousePage;
    }

    @Override
    public List<Warehouse> searchByKeyword(String keyword) {
        // 构建查询条件
        LambdaQueryWrapper<WarehousePO> wrapper = new LambdaQueryWrapper<>();

        // 如果关键字不为空，在仓库名称和仓库编码中模糊匹配
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(WarehousePO::getWarehouseName, keyword)
                    .or()
                    .like(WarehousePO::getWarehouseCode, keyword));
        }

        // 租户ID过滤（多租户隔离）
        wrapper.eq(WarehousePO::getTenantId, TenantContextHolder.getTenantId());

        // 按创建时间倒序排列，限制20条
        wrapper.orderByDesc(WarehousePO::getCreateTime);
        wrapper.last("LIMIT 20");

        // 执行查询
        List<WarehousePO> poList = warehouseMapper.selectList(wrapper);

        // 转换为领域实体列表
        return poList.stream()
                .map(WarehousePoConvert.INSTANCE::warehousePOToEntity)
                .collect(Collectors.toList());
    }

    /**
     * 应用排序条件
     *
     * @param wrapper        查询包装器
     * @param orderBy        排序字段
     * @param orderDirection 排序方向
     */
    private void applySorting(LambdaQueryWrapper<WarehousePO> wrapper, String orderBy, String orderDirection) {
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
                    wrapper.orderByAsc(WarehousePO::getCreateTime);
                } else {
                    wrapper.orderByDesc(WarehousePO::getCreateTime);
                }
                break;
            case "updateTime":
                if (isAsc) {
                    wrapper.orderByAsc(WarehousePO::getUpdateTime);
                } else {
                    wrapper.orderByDesc(WarehousePO::getUpdateTime);
                }
                break;
            case "warehouseName":
                if (isAsc) {
                    wrapper.orderByAsc(WarehousePO::getWarehouseName);
                } else {
                    wrapper.orderByDesc(WarehousePO::getWarehouseName);
                }
                break;
            case "region":
                if (isAsc) {
                    wrapper.orderByAsc(WarehousePO::getRegion);
                } else {
                    wrapper.orderByDesc(WarehousePO::getRegion);
                }
                break;
            default:
                // 未知字段，默认按创建时间倒序
                wrapper.orderByDesc(WarehousePO::getCreateTime);
                break;
        }
    }
}
