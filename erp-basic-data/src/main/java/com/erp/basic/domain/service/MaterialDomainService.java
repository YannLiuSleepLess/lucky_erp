package com.erp.basic.domain.service;

import com.erp.basic.domain.entity.Material;

import java.math.BigDecimal;
import java.util.List;

/**
 * 物料领域服务接口
 * 负责物料相关的核心业务逻辑和跨聚合协调
 *
 * @author ERP Team
 */
public interface MaterialDomainService {

    /**
     * 启用物料
     * <p>包含完整的业务规则校验：</p>
     * <ul>
     *   <li>必须有供应商关系</li>
     *   <li>必须设置默认供应商</li>
     *   <li>默认供应商的供应关系状态必须是"可供应"</li>
     *   <li>默认供应商本身必须是"启用"状态（跨聚合校验）</li>
     * </ul>
     *
     * @param material 物料实体
     */
    void enableMaterial(Material material);

    /**
     * 禁用物料
     *
     * @param material 物料实体
     */
    void disableMaterial(Material material);

    /**
     * 绑定物料供应商关系
     * <p>处理新增或更新供应商关系的复杂逻辑：</p>
     * <ul>
     *   <li>检查是否已存在该供应商关系</li>
     *   <li>处理默认供应商的设置逻辑</li>
     *   <li>校验供应商状态的合法性</li>
     * </ul>
     *
     * @param material     物料实体
     * @param supplierId   供应商ID
     * @param supplyPrice  供应价格
     * @param deliveryDays 交货天数
     * @param status       供应关系状态
     * @param isDefault    是否设为默认供应商
     */
    void bindSupplierRelation(Material material, Long supplierId, BigDecimal supplyPrice,
                              Integer deliveryDays, Integer status, Boolean isDefault);

    /**
     * 解除物料与供应商的绑定关系
     * <p>包含业务规则校验：</p>
     * <ul>
     *   <li>检查该供应商关系是否存在</li>
     *   <li>默认供应商不能直接删除</li>
     * </ul>
     *
     * @param material   物料实体
     * @param supplierId 供应商ID
     */
    void unbindSupplierRelation(Material material, Long supplierId);

    /**
     * 批量校验物料是否可用指定供应商
     * <p>用于采购订单等场景的批量验证</p>
     *
     * @param materials  物料列表
     * @param supplierId 供应商ID
     * @return 不可用的物料ID列表（空表示全部可用）
     */
    List<Long> validateMaterialSupplier(List<Material> materials, Long supplierId);

    /**
     * 处理默认供应商设置逻辑
     * <p>确保物料始终有一个有效的默认供应商</p>
     *
     * @param material   物料实体
     * @param supplierId 供应商ID
     * @param isDefault  是否设为默认供应商
     */
    void handleDefaultSupplier(Material material, Long supplierId, Boolean isDefault);

    /**
     * 校验物料是否可以被删除
     * <p>检查是否有库存记录、采购订单等业务数据引用</p>
     *
     * @param materialId 物料ID
     * @return 是否可以删除
     */
    boolean canDeleteMaterial(Long materialId);
}
