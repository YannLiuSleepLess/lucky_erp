package com.erp.basic.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.basic.domain.dto.DefaultSupplierInfoDTO;
import com.erp.basic.domain.dto.req.MaterialPageQueryReqDTO;
import com.erp.basic.domain.entity.Material;
import com.erp.basic.domain.entity.MaterialSupplierRelation;
import com.erp.basic.domain.repository.MaterialRepository;
import com.erp.basic.infrastructure.convert.MaterialPoConvert;
import com.erp.basic.infrastructure.convert.MaterialSupplierRelationPoConvert;
import com.erp.basic.infrastructure.mapper.MaterialMapper;
import com.erp.basic.infrastructure.mapper.MaterialSupplierRelationMapper;
import com.erp.basic.infrastructure.po.MaterialPO;
import com.erp.basic.infrastructure.po.MaterialSupplierRelationPO;
import com.erp.common.tenant.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 物料仓储实现
 * <p>基于MyBatis-Plus实现物料数据的持久化操作</p>
 */
@Repository
@RequiredArgsConstructor
public class MaterialDBRepository implements MaterialRepository {

    private final MaterialMapper materialMapper;
    private final MaterialSupplierRelationMapper materialSupplierRelationMapper;

    @Transactional
    @Override
    public void save(Material material) {
        MaterialPO materialPO = MaterialPoConvert.INSTANCE.materialToPO(material);
        materialMapper.insert(materialPO);

        // 保存供应商关系
        if (material.getSupplierRelations() != null && !material.getSupplierRelations().isEmpty()) {
            List<MaterialSupplierRelationPO> relationPOs = MaterialSupplierRelationPoConvert.INSTANCE
                    .entityListToPoList(material.getSupplierRelations());
            for (MaterialSupplierRelationPO relationPO : relationPOs) {
                relationPO.setMaterialId(materialPO.getId());
                materialSupplierRelationMapper.insert(relationPO);
            }
        }
    }

    @Transactional
    @Override
    public void update(Material material) {
        MaterialPO materialPO = MaterialPoConvert.INSTANCE.materialToPO(material);
        materialMapper.updateById(materialPO);

        // 处理供应商关系：先删除旧的，再插入新的
        materialSupplierRelationMapper.deleteByMaterialId(materialPO.getId());

        if (material.getSupplierRelations() != null && !material.getSupplierRelations().isEmpty()) {
            List<MaterialSupplierRelationPO> relationPOs = MaterialSupplierRelationPoConvert.INSTANCE
                    .entityListToPoList(material.getSupplierRelations());
            for (MaterialSupplierRelationPO relationPO : relationPOs) {
                relationPO.setId(null); // 清除ID，作为新记录插入
                relationPO.setMaterialId(materialPO.getId());
                materialSupplierRelationMapper.insert(relationPO);
            }
        }
    }

    @Transactional
    @Override
    public void deleteById(Long id) {
        materialMapper.deleteById(id);
        // 删除关联的供应商关系
        materialSupplierRelationMapper.deleteByMaterialId(id);
    }

    @Override
    public Material findById(Long id) {
        LambdaQueryWrapper<MaterialPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MaterialPO::getId, id);
        wrapper.eq(MaterialPO::getTenantId, TenantContextHolder.getTenantId());
        MaterialPO materialPO = materialMapper.selectOne(wrapper);
        if (materialPO == null) {
            return null;
        }

        // 查询供应商关系
        List<MaterialSupplierRelationPO> relationPOs = materialSupplierRelationMapper.selectByMaterialId(id);
        List<MaterialSupplierRelation> relations =
                MaterialSupplierRelationPoConvert.INSTANCE.poListToEntityList(relationPOs);

        Material material = MaterialPoConvert.INSTANCE.materialPOToEntity(materialPO);
        material.setSupplierRelations(relations);
        return material;
    }

    @Override
    public List<Material> findByCategoryId(Long categoryId) {
        // 注意：数据库中category是VARCHAR字段，存储分类名称
        // 此方法保留以兼容接口，但实际应该使用findByCategory(String category)
        LambdaQueryWrapper<MaterialPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MaterialPO::getTenantId, TenantContextHolder.getTenantId());
        List<MaterialPO> poList = materialMapper.selectList(wrapper);
        return poList.stream()
                .map(MaterialPoConvert.INSTANCE::materialPOToEntity)
                .collect(Collectors.toList());
    }

    @Override
    public List<Material> findByStatus(Integer status) {
        LambdaQueryWrapper<MaterialPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MaterialPO::getStatus, status);
        wrapper.eq(MaterialPO::getTenantId, TenantContextHolder.getTenantId());
        List<MaterialPO> poList = materialMapper.selectList(wrapper);
        return poList.stream()
                .map(MaterialPoConvert.INSTANCE::materialPOToEntity)
                .collect(Collectors.toList());
    }

    @Override
    public List<Material> findByTenantId(Long tenantId) {
        LambdaQueryWrapper<MaterialPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MaterialPO::getTenantId, tenantId);
        List<MaterialPO> poList = materialMapper.selectList(wrapper);
        return poList.stream()
                .map(MaterialPoConvert.INSTANCE::materialPOToEntity)
                .collect(Collectors.toList());
    }

    @Override
    public List<Material> findAll() {
        LambdaQueryWrapper<MaterialPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MaterialPO::getTenantId, TenantContextHolder.getTenantId());
        List<MaterialPO> poList = materialMapper.selectList(wrapper);
        return poList.stream()
                .map(MaterialPoConvert.INSTANCE::materialPOToEntity)
                .collect(Collectors.toList());
    }

    @Override
    public IPage<Material> pageQuery(MaterialPageQueryReqDTO queryReqDTO) {
        // 创建分页对象
        Page<MaterialPO> page = new Page<>(queryReqDTO.getPageNum(), queryReqDTO.getPageSize());

        // 构建查询条件
        LambdaQueryWrapper<MaterialPO> wrapper = new LambdaQueryWrapper<>();

        // 物料名称模糊查询
        if (StringUtils.hasText(queryReqDTO.getMaterialName())) {
            wrapper.like(MaterialPO::getMaterialName, queryReqDTO.getMaterialName());
        }

        // 物料编码模糊查询
        if (StringUtils.hasText(queryReqDTO.getMaterialCode())) {
            wrapper.like(MaterialPO::getMaterialCode, queryReqDTO.getMaterialCode());
        }

        // 分类精确匹配
        if (StringUtils.hasText(queryReqDTO.getCategory())) {
            wrapper.eq(MaterialPO::getCategory, queryReqDTO.getCategory());
        }

        // 品牌模糊查询
        if (StringUtils.hasText(queryReqDTO.getBrand())) {
            wrapper.like(MaterialPO::getBrand, queryReqDTO.getBrand());
        }

        // 状态精确匹配
        if (queryReqDTO.getStatus() != null) {
            wrapper.eq(MaterialPO::getStatus, queryReqDTO.getStatus());
        }

        // 租户隔离
        wrapper.eq(MaterialPO::getTenantId, TenantContextHolder.getTenantId());

        // 应用排序
        applySorting(wrapper, queryReqDTO.getOrderBy(), queryReqDTO.getOrderDirection());

        // 执行分页查询
        IPage<MaterialPO> poPage = materialMapper.selectPage(page, wrapper);

        // 转换为领域实体分页对象
        Page<Material> materialPage = new Page<>(poPage.getCurrent(), poPage.getSize(), poPage.getTotal());
        List<Material> materialList = poPage.getRecords().stream()
                .map(MaterialPoConvert.INSTANCE::materialPOToEntity)
                .collect(Collectors.toList());
        materialPage.setRecords(materialList);

        return materialPage;
    }

    @Override
    public List<Material> searchByKeyword(String keyword) {
        // 构建查询条件
        LambdaQueryWrapper<MaterialPO> wrapper = new LambdaQueryWrapper<>();

        // 如果有关键词，在物料名称或物料编码中模糊匹配
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(MaterialPO::getMaterialName, keyword)
                    .or()
                    .like(MaterialPO::getMaterialCode, keyword));
        }

        // 租户隔离
        wrapper.eq(MaterialPO::getTenantId, TenantContextHolder.getTenantId());

        // 按创建时间倒序，限制20条
        wrapper.orderByDesc(MaterialPO::getCreateTime);
        wrapper.last("LIMIT 20");

        List<MaterialPO> poList = materialMapper.selectList(wrapper);
        return poList.stream()
                .map(MaterialPoConvert.INSTANCE::materialPOToEntity)
                .collect(Collectors.toList());
    }

    /**
     * 应用排序条件
     *
     * @param wrapper        查询包装器
     * @param orderBy        排序字段
     * @param orderDirection 排序方向
     */
    private void applySorting(LambdaQueryWrapper<MaterialPO> wrapper, String orderBy, String orderDirection) {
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
                    wrapper.orderByAsc(MaterialPO::getCreateTime);
                } else {
                    wrapper.orderByDesc(MaterialPO::getCreateTime);
                }
                break;
            case "updateTime":
                if (isAsc) {
                    wrapper.orderByAsc(MaterialPO::getUpdateTime);
                } else {
                    wrapper.orderByDesc(MaterialPO::getUpdateTime);
                }
                break;
            case "materialName":
                if (isAsc) {
                    wrapper.orderByAsc(MaterialPO::getMaterialName);
                } else {
                    wrapper.orderByDesc(MaterialPO::getMaterialName);
                }
                break;
            case "price":
                if (isAsc) {
                    wrapper.orderByAsc(MaterialPO::getPrice);
                } else {
                    wrapper.orderByDesc(MaterialPO::getPrice);
                }
                break;
            case "category":
                if (isAsc) {
                    wrapper.orderByAsc(MaterialPO::getCategory);
                } else {
                    wrapper.orderByDesc(MaterialPO::getCategory);
                }
                break;
            default:
                // 未知字段，默认按创建时间倒序
                wrapper.orderByDesc(MaterialPO::getCreateTime);
                break;
        }
    }

    @Override
    public List<Material> findByDefaultSupplierIdAndEnabled(Long supplierId) {
        // 查询所有已启用的物料
        LambdaQueryWrapper<MaterialPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MaterialPO::getStatus, 1); // 已启用
        wrapper.eq(MaterialPO::getTenantId, TenantContextHolder.getTenantId());
        List<MaterialPO> poList = materialMapper.selectList(wrapper);

        // 过滤出默认供应商是指定供应商的物料
        return poList.stream()
                .map(po -> {
                    Material material = MaterialPoConvert.INSTANCE.materialPOToEntity(po);
                    // 查询该物料的供应商关系
                    List<MaterialSupplierRelationPO> relationPOs =
                            materialSupplierRelationMapper.selectByMaterialId(po.getId());
                    List<MaterialSupplierRelation> relations =
                            MaterialSupplierRelationPoConvert.INSTANCE.poListToEntityList(relationPOs);
                    material.setSupplierRelations(relations);
                    return material;
                })
                .filter(material -> {
                    // 检查是否有默认供应商且是指定的supplierId
                    return material.getDefaultSupplier() != null &&
                            material.getDefaultSupplier().getSupplierId().equals(supplierId);
                })
                .collect(Collectors.toList());
    }

    @Transactional
    @Override
    public void deleteSupplierRelation(Long materialId, Long supplierId) {
        LambdaQueryWrapper<MaterialSupplierRelationPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MaterialSupplierRelationPO::getMaterialId, materialId);
        wrapper.eq(MaterialSupplierRelationPO::getSupplierId, supplierId);
        materialSupplierRelationMapper.delete(wrapper);
    }

    @Override
    public List<DefaultSupplierInfoDTO> batchGetDefaultSupplierInfo(List<Long> materialIds) {
        if (materialIds == null || materialIds.isEmpty()) {
            return Collections.emptyList();
        }

        // 使用Mapper XML中的联表查询
        Long tenantId = TenantContextHolder.getTenantId();
        return materialSupplierRelationMapper.batchGetDefaultSupplierInfo(materialIds, tenantId);
    }
}
