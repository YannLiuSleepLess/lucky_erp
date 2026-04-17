package com.erp.basic.application.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.basic.application.assembler.MaterialConvert;
import com.erp.basic.application.assembler.MaterialPageConvert;
import com.erp.basic.application.dto.BindSupplierRelationReqDTO;
import com.erp.basic.application.dto.MaterialItemDTO;
import com.erp.basic.application.dto.MaterialReqDTO;
import com.erp.basic.application.dto.MaterialRespDTO;
import com.erp.basic.application.dto.req.MaterialPageQueryReqDTO;
import com.erp.basic.application.dto.req.UnbindSupplierRelationReqDTO;
import com.erp.basic.constant.MaterialConstant;
import com.erp.basic.domain.entity.Material;
import com.erp.basic.domain.entity.MaterialSupplierRelation;
import com.erp.basic.domain.entity.Supplier;
import com.erp.basic.domain.entity.valueobject.MaterialInfo;
import com.erp.basic.domain.repository.MaterialRepository;
import com.erp.basic.domain.repository.SupplierRepository;
import com.erp.basic.exception.BasicDataErrorCodeEnum;
import com.erp.common.exception.BusinessException;
import com.erp.common.result.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 物料应用服务
 * 负责物料相关的业务流程编排
 *
 * @author ERP Team
 */
@Service
@RequiredArgsConstructor
public class MaterialAppService {

    private final MaterialRepository materialRepository;
    private final SupplierRepository supplierRepository;

    @Transactional(rollbackFor = Exception.class)
    public void createMaterial(MaterialReqDTO reqDTO) {
        Material material = MaterialConvert.INSTANCE.materialReqDTOToEntityConvert(reqDTO);
        // 新创建的物料默认为禁用状态,需要配置供应商后才能启用
        material.setStatus(MaterialConstant.STATUS_DISABLED);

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

        // 校验:默认供应商本身必须是"启用"状态
        MaterialSupplierRelation defaultSupplier = material.getDefaultSupplier();
        if (defaultSupplier != null) {
            Supplier supplier = supplierRepository.findById(defaultSupplier.getSupplierId());
            if (supplier == null || !supplier.isValid()) {
                throw new BusinessException(BasicDataErrorCodeEnum.MATERIAL_DEFAULT_SUPPLIER_DISABLED);
            }
        }

        material.enable();
        materialRepository.update(material);
    }

    @Transactional(rollbackFor = Exception.class)
    public void disableMaterial(Long id) {
        Material material = materialRepository.findById(id);
        if (material == null) {
            throw new BusinessException(BasicDataErrorCodeEnum.MATERIAL_NOT_FOUND);
        }
        material.disable();
        materialRepository.update(material);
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

        // 找出所有没有配置该供应商或供应商状态不可用的物料
        return materialIds.stream()
                .filter(materialId -> {
                    Material material = materialRepository.findById(materialId);
                    if (material == null || material.getSupplierRelations() == null) {
                        return true; // 物料不存在或没有关系,视为不可用
                    }

                    // 查找是否有该供应商的关系且状态为可供应(1)
                    boolean hasValidRelation = material.getSupplierRelations().stream()
                            .anyMatch(relation ->
                                    relation.getSupplierId().equals(supplierId) &&
                                            relation.getStatus() != null &&
                                            relation.getStatus() == 1
                            );

                    return !hasValidRelation;
                })
                .collect(Collectors.toList());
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

        // 检查是否已存在该供应商关系
        boolean exists = material.getSupplierRelations().stream()
                .anyMatch(r -> r.getSupplierId().equals(reqDTO.getSupplierId()));

        MaterialSupplierRelation relation;
        if (exists) {
            // 更新现有关系
            relation = material.getSupplierRelations().stream()
                    .filter(r -> r.getSupplierId().equals(reqDTO.getSupplierId()))
                    .findFirst()
                    .orElseThrow(() -> new BusinessException(BasicDataErrorCodeEnum.MATERIAL_SUPPLIER_RELATION_NOT_FOUND));

            relation.setSupplyPrice(reqDTO.getSupplyPrice());
            relation.setDeliveryDays(reqDTO.getDeliveryDays());
            if (reqDTO.getStatus() != null) {
                relation.setStatus(reqDTO.getStatus());
            }

            // 处理默认供应商设置
            handleDefaultSupplier(material, reqDTO.getSupplierId(), reqDTO.getIsDefault());
        } else {
            // 创建新关系
            material.addSupplier(
                    reqDTO.getSupplierId(),
                    reqDTO.getSupplyPrice(),
                    reqDTO.getDeliveryDays()
            );

            // 获取刚添加的关系
            relation = material.getSupplierRelations().stream()
                    .filter(r -> r.getSupplierId().equals(reqDTO.getSupplierId()))
                    .findFirst()
                    .orElseThrow(() -> new BusinessException(BasicDataErrorCodeEnum.MATERIAL_SUPPLIER_RELATION_NOT_FOUND));

            // 设置状态
            if (reqDTO.getStatus() != null) {
                relation.setStatus(reqDTO.getStatus());
            }

            // 处理默认供应商设置
            handleDefaultSupplier(material, reqDTO.getSupplierId(), reqDTO.getIsDefault());
        }

        materialRepository.update(material);
    }

    /**
     * 处理默认供应商设置逻辑
     *
     * @param material   物料实体
     * @param supplierId 供应商ID
     * @param isDefault  是否设为默认供应商
     */
    private void handleDefaultSupplier(Material material, Long supplierId, Boolean isDefault) {
        if (Boolean.TRUE.equals(isDefault)) {
            // 设置为默认供应商
            material.setDefaultSupplier(supplierId);
        } else if (Boolean.FALSE.equals(isDefault)) {
            // 如果明确指定为非默认，且当前是默认供应商，则取消默认
            MaterialSupplierRelation currentDefault = material.getDefaultSupplier();
            if (currentDefault != null && currentDefault.getSupplierId().equals(supplierId)) {
                // 注意：取消默认后需要指定新的默认供应商，这里暂不处理，由业务决定
                // 如果需要自动指定，可以在这里添加逻辑
            }
        }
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

        // 2. 检查该供应商关系是否存在
        MaterialSupplierRelation relation = material.getSupplierRelations().stream()
                .filter(r -> r.getSupplierId().equals(reqDTO.getSupplierId()))
                .findFirst()
                .orElseThrow(() -> new BusinessException(
                        String.format("物料[ID:%s]未绑定供应商[ID:%s]", reqDTO.getMaterialId(), reqDTO.getSupplierId())
                ));

        // 3. 校验:默认供应商不能直接删除
        if (relation.getIsDefault() != null && relation.getIsDefault() == 1) {
            throw new BusinessException(BasicDataErrorCodeEnum.MATERIAL_DEFAULT_SUPPLIER_CANNOT_DELETE);
        }

        // 4. 执行删除
        materialRepository.deleteSupplierRelation(reqDTO.getMaterialId(), reqDTO.getSupplierId());
    }

    /**
     * 批量查询物料信息（供其他服务调用）
     *
     * @param materialIds 物料ID列表
     * @return Map<物料ID, 物料信息>
     */
    @Transactional(readOnly = true)
    public Map<Long, MaterialInfoDTO> batchQueryMaterials(List<Long> materialIds) {
        if (CollectionUtils.isEmpty(materialIds)) {
            return new HashMap<>();
        }

        Map<Long, MaterialInfoDTO> result = new HashMap<>();
        for (Long materialId : materialIds) {
            Material material = materialRepository.findById(materialId);
            if (material != null) {
                MaterialInfoDTO dto = new MaterialInfoDTO();
                dto.setId(material.getId());
                dto.setMaterialName(material.getMaterialInfo().getMaterialName());
                dto.setMaterialCode(material.getMaterialInfo().getMaterialCode());
                dto.setSpec(material.getMaterialInfo().getSpec());
                dto.setUnit(material.getMaterialInfo().getUnit());
                result.put(materialId, dto);
            }
        }
        return result;
    }

    /**
     * 物料信息DTO（简化版，用于批量查询）
     */
    @lombok.Data
    public static class MaterialInfoDTO {
        private Long id;
        private String materialName;
        private String materialCode;
        private String spec;
        private String unit;
    }
}
