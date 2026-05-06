package com.erp.basic.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.basic.domain.dto.req.SupplierPageQueryReqDTO;
import com.erp.basic.domain.entity.MaterialSupplierRelation;
import com.erp.basic.domain.entity.Supplier;
import com.erp.basic.domain.repository.SupplierRepository;
import com.erp.basic.infrastructure.convert.MaterialSupplierRelationPoConvert;
import com.erp.basic.infrastructure.convert.SupplierPoConvert;
import com.erp.basic.infrastructure.mapper.MaterialMapper;
import com.erp.basic.infrastructure.mapper.MaterialSupplierRelationMapper;
import com.erp.basic.infrastructure.mapper.SupplierMapper;
import com.erp.basic.infrastructure.po.MaterialPO;
import com.erp.basic.infrastructure.po.MaterialSupplierRelationPO;
import com.erp.basic.infrastructure.po.SupplierPO;
import com.erp.common.tenant.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 供应商仓储实现
 * <p>基于MyBatis-Plus实现供应商数据的持久化操作</p>
 */
@Repository
@RequiredArgsConstructor
public class SupplierDBRepository implements SupplierRepository {

    private final SupplierMapper supplierMapper;
    private final MaterialSupplierRelationMapper materialSupplierRelationMapper;
    private final MaterialMapper materialMapper;

    @Override
    public void save(Supplier supplier) {
        SupplierPO supplierPO = SupplierPoConvert.INSTANCE.supplierToPO(supplier);
        supplierMapper.insert(supplierPO);
    }

    @Override
    public void update(Supplier supplier) {
        SupplierPO supplierPO = SupplierPoConvert.INSTANCE.supplierToPO(supplier);
        supplierMapper.updateById(supplierPO);
    }

    @Override
    public void deleteById(Long id) {
        supplierMapper.deleteById(id);
    }

    @Override
    public Supplier findById(Long id) {
        LambdaQueryWrapper<SupplierPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SupplierPO::getId, id);
        wrapper.eq(SupplierPO::getTenantId, TenantContextHolder.getTenantId());
        SupplierPO supplierPO = supplierMapper.selectOne(wrapper);
        if (supplierPO == null) {
            return null;
        }
        return SupplierPoConvert.INSTANCE.supplierPOToEntity(supplierPO);
    }

    @Override
    public List<Supplier> findByStatus(Integer status) {
        LambdaQueryWrapper<SupplierPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SupplierPO::getStatus, status);
        wrapper.eq(SupplierPO::getTenantId, TenantContextHolder.getTenantId());
        List<SupplierPO> poList = supplierMapper.selectList(wrapper);
        return poList.stream()
                .map(SupplierPoConvert.INSTANCE::supplierPOToEntity)
                .collect(Collectors.toList());
    }

    @Override
    public List<Supplier> findByTenantId(Long tenantId) {
        LambdaQueryWrapper<SupplierPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SupplierPO::getTenantId, tenantId);
        List<SupplierPO> poList = supplierMapper.selectList(wrapper);
        return poList.stream()
                .map(SupplierPoConvert.INSTANCE::supplierPOToEntity)
                .collect(Collectors.toList());
    }

    @Override
    public List<Supplier> findAll() {
        LambdaQueryWrapper<SupplierPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SupplierPO::getTenantId, TenantContextHolder.getTenantId());
        List<SupplierPO> poList = supplierMapper.selectList(wrapper);
        return poList.stream()
                .map(SupplierPoConvert.INSTANCE::supplierPOToEntity)
                .collect(Collectors.toList());
    }

    @Override
    public IPage<Supplier> pageQuery(SupplierPageQueryReqDTO queryReqDTO) {
        // 创建分页对象
        Page<SupplierPO> page = new Page<>(queryReqDTO.getPageNum(), queryReqDTO.getPageSize());

        // 构建查询条件
        LambdaQueryWrapper<SupplierPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SupplierPO::getTenantId, TenantContextHolder.getTenantId());

        // 供应商名称模糊查询
        if (StringUtils.hasText(queryReqDTO.getSupplierName())) {
            wrapper.like(SupplierPO::getSupplierName, queryReqDTO.getSupplierName());
        }

        // 信用等级精确匹配
        if (StringUtils.hasText(queryReqDTO.getCreditRating())) {
            wrapper.eq(SupplierPO::getCreditRating, queryReqDTO.getCreditRating());
        }

        // 状态精确匹配
        if (queryReqDTO.getStatus() != null) {
            wrapper.eq(SupplierPO::getStatus, queryReqDTO.getStatus());
        }

        // 应用排序
        applySorting(wrapper, queryReqDTO.getOrderBy(), queryReqDTO.getOrderDirection());

        // 执行分页查询
        IPage<SupplierPO> poPage = supplierMapper.selectPage(page, wrapper);

        // 转换为领域实体分页对象
        Page<Supplier> supplierPage = new Page<>(poPage.getCurrent(), poPage.getSize(), poPage.getTotal());
        List<Supplier> supplierList = poPage.getRecords().stream()
                .map(SupplierPoConvert.INSTANCE::supplierPOToEntity)
                .collect(Collectors.toList());
        supplierPage.setRecords(supplierList);

        return supplierPage;
    }

    /**
     * 应用排序条件
     *
     * @param wrapper        查询包装器
     * @param orderBy        排序字段
     * @param orderDirection 排序方向
     */
    private void applySorting(LambdaQueryWrapper<SupplierPO> wrapper, String orderBy, String orderDirection) {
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
                    wrapper.orderByAsc(SupplierPO::getCreateTime);
                } else {
                    wrapper.orderByDesc(SupplierPO::getCreateTime);
                }
                break;
            case "updateTime":
                if (isAsc) {
                    wrapper.orderByAsc(SupplierPO::getUpdateTime);
                } else {
                    wrapper.orderByDesc(SupplierPO::getUpdateTime);
                }
                break;
            case "supplierName":
                if (isAsc) {
                    wrapper.orderByAsc(SupplierPO::getSupplierName);
                } else {
                    wrapper.orderByDesc(SupplierPO::getSupplierName);
                }
                break;
            case "creditRating":
                if (isAsc) {
                    wrapper.orderByAsc(SupplierPO::getCreditRating);
                } else {
                    wrapper.orderByDesc(SupplierPO::getCreditRating);
                }
                break;
            default:
                // 未知字段，默认按创建时间倒序
                wrapper.orderByDesc(SupplierPO::getCreateTime);
                break;
        }
    }

    @Override
    public List<MaterialSupplierRelation> findMaterialRelationsBySupplierId(Long supplierId) {
        // 查询该供应商的所有物料关系
        LambdaQueryWrapper<MaterialSupplierRelationPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MaterialSupplierRelationPO::getSupplierId, supplierId);
        List<MaterialSupplierRelationPO> relationPOs = materialSupplierRelationMapper.selectList(wrapper);

        if (CollectionUtils.isEmpty(relationPOs)) {
            return Collections.emptyList();
        }

        // 转换为实体并填充物料信息
        return relationPOs.stream().map(relationPO -> {
            MaterialSupplierRelation relation = MaterialSupplierRelationPoConvert.INSTANCE.poToEntity(relationPO);

            // 查询物料信息
            MaterialPO materialPO = materialMapper.selectById(relationPO.getMaterialId());
            if (materialPO != null) {
                // 将物料名称和编码设置到关系中（这里需要扩展MaterialSupplierRelation或创建新的DTO）
                // 由于MaterialSupplierRelation是领域对象，我们在这里只返回基本关系
                // 物料详细信息在应用层组装
            }

            return relation;
        }).collect(Collectors.toList());
    }

    @Override
    public List<Supplier> findByKeyword(String keyword) {
        LambdaQueryWrapper<SupplierPO> wrapper = new LambdaQueryWrapper<>();

        // 如果有关键词，进行模糊查询（供应商名称或供应商编码）
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(SupplierPO::getSupplierName, keyword)
                    .or()
                    .like(SupplierPO::getSupplierCode, keyword));
        }

        // 租户隔离
        wrapper.eq(SupplierPO::getTenantId, TenantContextHolder.getTenantId());

        // 按创建时间倒序，限制返回20条
        wrapper.orderByDesc(SupplierPO::getCreateTime);
        wrapper.last("LIMIT 20");

        List<SupplierPO> poList = supplierMapper.selectList(wrapper);
        return poList.stream()
                .map(SupplierPoConvert.INSTANCE::supplierPOToEntity)
                .collect(Collectors.toList());
    }
}
