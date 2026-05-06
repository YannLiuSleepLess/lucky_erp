package com.erp.basic.domain.service.impl;

import com.erp.basic.domain.entity.Material;
import com.erp.basic.domain.entity.MaterialSupplierRelation;
import com.erp.basic.domain.entity.Supplier;
import com.erp.basic.domain.repository.MaterialRepository;
import com.erp.basic.domain.repository.SupplierRepository;
import com.erp.basic.domain.service.MaterialDomainService;
import com.erp.basic.exception.BasicDataErrorCodeEnum;
import com.erp.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 物料领域服务实现
 * <p>负责物料相关的核心业务逻辑和跨聚合协调</p>
 * <p>领域服务职责：</p>
 * <ul>
 *   <li>封装复杂的业务规则校验</li>
 *   <li>协调多个聚合根（Material + Supplier）</li>
 *   <li>保护领域不变量</li>
 * </ul>
 *
 * @author ERP Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MaterialDomainServiceImpl implements MaterialDomainService {

    private final MaterialRepository materialRepository;
    private final SupplierRepository supplierRepository;

    @Override
    public void enableMaterial(Material material) {
        // 1. 实体内部校验（在 Material.enable() 中已包含部分校验）
        // - 必须有供应商关系
        // - 必须设置默认供应商
        // - 默认供应商的供应关系状态必须是"可供应"

        // 2. 跨聚合校验：默认供应商本身必须是"启用"状态
        MaterialSupplierRelation defaultSupplier = material.getDefaultSupplier();
        if (defaultSupplier != null) {
            Supplier supplier = supplierRepository.findById(defaultSupplier.getSupplierId());
            if (supplier == null || !supplier.isValid()) {
                throw new BusinessException(BasicDataErrorCodeEnum.MATERIAL_DEFAULT_SUPPLIER_DISABLED);
            }
        }

        // 3. 执行启用操作
        material.enable();
        materialRepository.update(material);

        log.info("物料[ID:{}]已成功启用", material.getId());
    }

    @Override
    public void disableMaterial(Material material) {
        // 禁用物料通常没有复杂的业务规则，直接调用实体方法
        material.disable();
        materialRepository.update(material);

        log.info("物料[ID:{}]已成功禁用", material.getId());
    }

    @Override
    public void bindSupplierRelation(Material material, Long supplierId, BigDecimal supplyPrice,
                                     Integer deliveryDays, Integer status, Boolean isDefault) {
        // 1. 检查是否已存在该供应商关系
        MaterialSupplierRelation existingRelation = material.getSupplierRelations().stream()
                .filter(r -> r.getSupplierId().equals(supplierId))
                .findFirst()
                .orElse(null);

        if (existingRelation != null) {
            // 更新现有关系
            updateExistingRelation(existingRelation, supplyPrice, deliveryDays, status);
        } else {
            // 创建新关系
            createNewRelation(material, supplierId, supplyPrice, deliveryDays, status);
        }

        // 2. 处理默认供应商设置
        handleDefaultSupplier(material, supplierId, isDefault);

        // 3. 持久化
        materialRepository.update(material);

        log.info("物料[ID:{}]与供应商[ID:{}]的绑定关系已{}",
                material.getId(), supplierId, existingRelation != null ? "更新" : "创建");
    }

    @Override
    public void unbindSupplierRelation(Material material, Long supplierId) {
        // 1. 检查该供应商关系是否存在
        MaterialSupplierRelation relation = material.getSupplierRelations().stream()
                .filter(r -> r.getSupplierId().equals(supplierId))
                .findFirst()
                .orElseThrow(() -> new BusinessException(
                        String.format("物料[ID:%s]未绑定供应商[ID:%s]", material.getId(), supplierId)
                ));

        // 2. 校验：默认供应商不能直接删除
        if (relation.getIsDefault() != null && relation.getIsDefault() == 1) {
            throw new BusinessException(BasicDataErrorCodeEnum.MATERIAL_DEFAULT_SUPPLIER_CANNOT_DELETE);
        }

        // 3. 执行删除（通过仓储层删除子实体）
        materialRepository.deleteSupplierRelation(material.getId(), supplierId);

        log.info("物料[ID:{}]与供应商[ID:{}]的绑定关系已解除", material.getId(), supplierId);
    }

    @Override
    public List<Long> validateMaterialSupplier(List<Material> materials, Long supplierId) {
        if (CollectionUtils.isEmpty(materials)) {
            return List.of();
        }

        // 找出所有没有配置该供应商或供应商状态不可用的物料
        return materials.stream()
                .filter(material -> {
                    if (material.getSupplierRelations() == null) {
                        return true; // 没有关系，视为不可用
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
                .map(Material::getId)
                .collect(Collectors.toList());
    }

    @Override
    public void handleDefaultSupplier(Material material, Long supplierId, Boolean isDefault) {
        if (Boolean.TRUE.equals(isDefault)) {
            // 设置为默认供应商
            material.setDefaultSupplier(supplierId);
            log.debug("物料[ID:{}]的默认供应商已设置为供应商[ID:{}]", material.getId(), supplierId);
        } else if (Boolean.FALSE.equals(isDefault)) {
            // 如果明确指定为非默认，且当前是默认供应商，则取消默认
            MaterialSupplierRelation currentDefault = material.getDefaultSupplier();
            if (currentDefault != null && currentDefault.getSupplierId().equals(supplierId)) {
                // 注意：取消默认后需要指定新的默认供应商，这里暂不处理
                // 如果需要自动指定，可以在这里添加逻辑
                log.warn("物料[ID:{}]取消了供应商[ID:{}]的默认标记，但未指定新的默认供应商",
                        material.getId(), supplierId);
            }
        }
    }

    @Override
    public boolean canDeleteMaterial(Long materialId) {
        // TODO: 未来需要检查是否有库存记录、采购订单等业务数据引用
        // 目前简化处理，只检查物料是否存在
        Material material = materialRepository.findById(materialId);
        return material != null;
    }

    /**
     * 更新现有的供应商关系
     *
     * @param relation     现有关系
     * @param supplyPrice  供应价格
     * @param deliveryDays 交货天数
     * @param status       状态
     */
    private void updateExistingRelation(MaterialSupplierRelation relation,
                                        BigDecimal supplyPrice,
                                        Integer deliveryDays,
                                        Integer status) {
        relation.setSupplyPrice(supplyPrice);
        relation.setDeliveryDays(deliveryDays);
        if (status != null) {
            relation.setStatus(status);
        }
    }

    /**
     * 创建新的供应商关系
     *
     * @param material     物料实体
     * @param supplierId   供应商ID
     * @param supplyPrice  供应价格
     * @param deliveryDays 交货天数
     * @param status       状态
     */
    private void createNewRelation(Material material, Long supplierId,
                                   BigDecimal supplyPrice,
                                   Integer deliveryDays,
                                   Integer status) {
        material.addSupplier(supplierId, supplyPrice, deliveryDays);

        // 获取刚添加的关系并设置状态
        MaterialSupplierRelation newRelation = material.getSupplierRelations().stream()
                .filter(r -> r.getSupplierId().equals(supplierId))
                .findFirst()
                .orElseThrow(() -> new BusinessException(
                        BasicDataErrorCodeEnum.MATERIAL_SUPPLIER_RELATION_NOT_FOUND
                ));

        if (status != null) {
            newRelation.setStatus(status);
        }
    }
}
