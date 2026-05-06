package com.erp.basic.application.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.basic.application.assembler.MaterialConvert;
import com.erp.basic.application.assembler.MaterialPageConvert;
import com.erp.basic.domain.dto.*;
import com.erp.basic.domain.dto.req.MaterialPageQueryReqDTO;
import com.erp.basic.domain.dto.req.UnbindSupplierRelationReqDTO;
import com.erp.basic.domain.dto.resp.MaterialSimpleRespDTO;
import com.erp.basic.domain.entity.Material;
import com.erp.basic.domain.entity.MaterialSupplierRelation;
import com.erp.basic.domain.entity.Supplier;
import com.erp.basic.domain.entity.valueobject.MaterialInfo;
import com.erp.basic.domain.repository.MaterialCacheRepository;
import com.erp.basic.domain.repository.MaterialRepository;
import com.erp.basic.domain.repository.SupplierRepository;
import com.erp.basic.domain.service.MaterialDomainService;
import com.erp.basic.exception.BasicDataErrorCodeEnum;
import com.erp.common.constant.CommonStatusConstant;
import com.erp.common.exception.BusinessException;
import com.erp.common.result.PageResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 物料应用服务
 * 负责物料相关的业务流程编排
 *
 * @author ERP Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MaterialAppService {

    private final MaterialRepository materialRepository;
    private final SupplierRepository supplierRepository;
    private final MaterialDomainService materialDomainService;
    private final MaterialCacheRepository materialCacheRepository;

    @Transactional(rollbackFor = Exception.class)
    public void createMaterial(MaterialReqDTO reqDTO) {
        Material material = MaterialConvert.INSTANCE.materialReqDTOToEntityConvert(reqDTO);
        // 新创建的物料默认为禁用状态,需要配置供应商后才能启用
        material.setStatus(CommonStatusConstant.STATUS_DISABLED);

        materialRepository.save(material);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateMaterial(MaterialReqDTO reqDTO) {
        if (reqDTO.getId() == null) {
            throw new BusinessException(BasicDataErrorCodeEnum.MATERIAL_ID_REQUIRED);
        }
        Material existingMaterial = materialRepository.findById(reqDTO.getId());
        if (existingMaterial == null) {
            throw new BusinessException(BasicDataErrorCodeEnum.MATERIAL_NOT_FOUND);
        }

        MaterialInfo newInfo = new MaterialInfo(
                reqDTO.getMaterialName(),
                reqDTO.getMaterialCode(),
                reqDTO.getSpec(),
                reqDTO.getUnit(),
                reqDTO.getPrice(),
                reqDTO.getCategory(),
                reqDTO.getBrand(),
                reqDTO.getPurchaseReferencePrice(),
                reqDTO.getSaleReferencePrice(),
                reqDTO.getRemark()
        );
        existingMaterial.updateInfo(newInfo);

        materialRepository.update(existingMaterial);

        // 清除该物料的缓存（依赖TTL自动过期）
        materialCacheRepository.evictMaterialCache(reqDTO.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteMaterial(Long id) {
        Material material = materialRepository.findById(id);
        if (material == null) {
            throw new BusinessException(BasicDataErrorCodeEnum.MATERIAL_NOT_FOUND);
        }
        materialRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public MaterialRespDTO getMaterialById(Long id) {
        Material material = materialRepository.findById(id);
        if (material == null) {
            throw new BusinessException(BasicDataErrorCodeEnum.MATERIAL_NOT_FOUND);
        }

        // 转换为DTO
        MaterialRespDTO respDTO = MaterialConvert.INSTANCE.materialToDTO(material);

        // 填充供应商关系中的供应商名称
        if (respDTO.getSupplierRelations() != null && !respDTO.getSupplierRelations().isEmpty()) {
            respDTO.getSupplierRelations().forEach(relation -> {
                Supplier supplier = supplierRepository.findById(relation.getSupplierId());
                if (supplier != null) {
                    relation.setSupplierName(supplier.getSupplierInfo().getSupplierName());
                }
            });
        }

        return respDTO;
    }

    @Transactional(readOnly = true)
    public List<MaterialRespDTO> getMaterialList() {
        List<Material> materials = materialRepository.findAll();
        return materials.stream()
                .map(MaterialConvert.INSTANCE::materialToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<MaterialRespDTO> getMaterialsByCategoryId(Long categoryId) {
        List<Material> materials = materialRepository.findByCategoryId(categoryId);
        return materials.stream()
                .map(MaterialConvert.INSTANCE::materialToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<MaterialRespDTO> getMaterialsByStatus(Integer status) {
        List<Material> materials = materialRepository.findByStatus(status);
        return materials.stream()
                .map(MaterialConvert.INSTANCE::materialToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(rollbackFor = Exception.class)
    public void enableMaterial(Long id) {
        Material material = materialRepository.findById(id);
        if (material == null) {
            throw new BusinessException(BasicDataErrorCodeEnum.MATERIAL_NOT_FOUND);
        }

        // 委托给领域服务处理复杂的启用规则
        materialDomainService.enableMaterial(material);
    }

    @Transactional(rollbackFor = Exception.class)
    public void disableMaterial(Long id) {
        Material material = materialRepository.findById(id);
        if (material == null) {
            throw new BusinessException(BasicDataErrorCodeEnum.MATERIAL_NOT_FOUND);
        }

        // 委托给领域服务处理禁用逻辑
        materialDomainService.disableMaterial(material);
    }

    /**
     * 分页查询物料
     * 支持按物料名称（模糊）、物料编码（模糊）、分类、品牌（模糊）、状态进行组合查询
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 物料分页结果
     */
    @Transactional(readOnly = true)
    public PageResult<MaterialItemDTO> pageQuery(MaterialPageQueryReqDTO queryReqDTO) {
        // 调用仓储层进行分页查询
        IPage<Material> materialPage = materialRepository.pageQuery(queryReqDTO);

        // 使用MapStruct转换物料列表
        List<MaterialItemDTO> itemList = MaterialPageConvert.INSTANCE.materialListToItemDTOList(materialPage.getRecords());

        return PageResult.of(
                materialPage.getTotal(),
                materialPage.getPages(),
                (int) materialPage.getCurrent(),
                (int) materialPage.getSize(),
                itemList
        );
    }

    /**
     * 根据关键词搜索物料
     * 在物料名称和物料编码中进行模糊匹配
     *
     * @param keyword 搜索关键词
     * @return 物料列表
     */
    @Transactional(readOnly = true)
    public List<MaterialRespDTO> searchByKeyword(String keyword) {
        List<Material> materials = materialRepository.searchByKeyword(keyword);
        return materials.stream()
                .map(MaterialConvert.INSTANCE::materialToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 查询物料的默认供应商ID
     *
     * @param materialId 物料ID
     * @return 默认供应商ID,如果没有则返回null
     */
    @Transactional(readOnly = true)
    public Long getDefaultSupplierId(Long materialId) {
        Material material = materialRepository.findById(materialId);
        if (material == null) {
            return null;
        }

        MaterialSupplierRelation defaultSupplier = material.getDefaultSupplier();
        return defaultSupplier != null ? defaultSupplier.getSupplierId() : null;
    }

    /**
     * 查询物料与供应商的供应价格
     *
     * @param materialId 物料ID
     * @param supplierId 供应商ID
     * @return 供应价格,如果关系不存在则返回null
     */
    @Transactional(readOnly = true)
    public BigDecimal getSupplyPrice(Long materialId, Long supplierId) {
        Material material = materialRepository.findById(materialId);
        if (material == null || material.getSupplierRelations() == null) {
            return null;
        }

        return material.getSupplierRelations().stream()
                .filter(relation -> relation.getSupplierId().equals(supplierId))
                .map(MaterialSupplierRelation::getSupplyPrice)
                .findFirst()
                .orElse(null);
    }

    /**
     * 批量查询物料的默认供应信息
     * <p>使用SQL联表查询，一次性获取所有物料的默认供应商信息</p>
     *
     * @param materialIds 物料ID列表
     * @return Map<物料ID, 默认供应信息>
     */
    @Transactional(readOnly = true)
    public Map<Long, DefaultSupplierInfoDTO> batchGetDefaultSupplierInfo(List<Long> materialIds) {
        if (materialIds == null || materialIds.isEmpty()) {
            return new HashMap<>();
        }

        // 通过仓储层执行联表查询
        List<DefaultSupplierInfoDTO> resultList = materialRepository.batchGetDefaultSupplierInfo(materialIds);

        // 转换为Map结构，key为materialId
        return resultList.stream()
                .collect(Collectors.toMap(
                        DefaultSupplierInfoDTO::getMaterialId,
                        dto -> dto,
                        (existing, replacement) -> existing
                ));
    }

    /**
     * 批量校验物料是否可用指定供应商
     *
     * @param materialIds 物料ID列表
     * @param supplierId  供应商ID
     * @return 不可用的物料ID列表(空表示全部可用)
     */
    @Transactional(readOnly = true)
    public List<Long> validateMaterialSupplier(List<Long> materialIds, Long supplierId) {
        if (CollectionUtils.isEmpty(materialIds)) {
            return List.of();
        }

        // 查询所有物料
        List<Material> materials = materialIds.stream()
                .map(materialRepository::findById)
                .filter(m -> m != null)
                .collect(Collectors.toList());

        // 委托给领域服务进行批量校验
        return materialDomainService.validateMaterialSupplier(materials, supplierId);
    }

    /**
     * 绑定物料供应商关系
     *
     * @param reqDTO 绑定请求参数
     */
    @Transactional(rollbackFor = Exception.class)
    public void bindSupplierRelation(BindSupplierRelationReqDTO reqDTO) {
        // 查询物料
        Material material = materialRepository.findById(reqDTO.getMaterialId());
        if (material == null) {
            throw new BusinessException(BasicDataErrorCodeEnum.MATERIAL_NOT_FOUND);
        }

        // 委托给领域服务处理复杂的绑定逻辑
        materialDomainService.bindSupplierRelation(
                material,
                reqDTO.getSupplierId(),
                reqDTO.getSupplyPrice(),
                reqDTO.getDeliveryDays(),
                reqDTO.getStatus(),
                reqDTO.getIsDefault()
        );
    }

    /**
     * 解除物料与供应商的绑定关系
     *
     * @param reqDTO 解除绑定请求参数
     */
    @Transactional(rollbackFor = Exception.class)
    public void unbindSupplierRelation(UnbindSupplierRelationReqDTO reqDTO) {
        // 1. 查询物料
        Material material = materialRepository.findById(reqDTO.getMaterialId());
        if (material == null) {
            throw new BusinessException(BasicDataErrorCodeEnum.MATERIAL_NOT_FOUND);
        }

        // 2. 委托给领域服务处理解除绑定的复杂逻辑
        materialDomainService.unbindSupplierRelation(material, reqDTO.getSupplierId());
    }

    /**
     * 批量查询物料信息（供其他服务调用）
     * <p>带Redis缓存优化，减少数据库查询压力</p>
     *
     * @param materialIds 物料ID列表
     * @return Map<物料ID, 物料信息>
     */
    @Transactional(readOnly = true)
    public Map<Long, MaterialSimpleRespDTO> batchQueryMaterials(List<Long> materialIds) {
        if (CollectionUtils.isEmpty(materialIds)) {
            return new HashMap<>();
        }

        // 1. 尝试从缓存获取
        Optional<Map<Long, MaterialSimpleRespDTO>> cachedResult =
                materialCacheRepository.getBatchMaterials(materialIds);

        if (cachedResult.isPresent()) {
            log.debug("命中物料批量查询缓存, size={}", cachedResult.get().size());
            return cachedResult.get();
        }

        // 2. 缓存未命中，查询数据库
        Map<Long, MaterialSimpleRespDTO> result = queryFromDatabase(materialIds);

        // 3. 写入缓存（5分钟过期）
        if (!result.isEmpty()) {
            materialCacheRepository.cacheBatchMaterials(materialIds, result, 300);
        }

        return result;
    }

    /**
     * 从数据库查询物料信息
     *
     * @param materialIds 物料ID列表
     * @return 物料信息Map
     */
    private Map<Long, MaterialSimpleRespDTO> queryFromDatabase(List<Long> materialIds) {
        Map<Long, MaterialSimpleRespDTO> result = new HashMap<>();
        for (Long materialId : materialIds) {
            Material material = materialRepository.findById(materialId);
            if (material != null) {
                // 使用 MapStruct 转换
                MaterialSimpleRespDTO dto = MaterialConvert.INSTANCE.materialToSimpleDTO(material);
                result.put(materialId, dto);
            }
        }
        return result;
    }
}
