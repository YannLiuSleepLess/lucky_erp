package com.erp.basic.domain.service;

import com.erp.basic.domain.entity.Supplier;

/**
 * 供应商领域服务接口
 * 负责供应商相关的核心业务逻辑
 *
 * @author ERP Team
 */
public interface SupplierDomainService {

    /**
     * 创建供应商
     *
     * @param supplier 供应商实体
     */
    void createSupplier(Supplier supplier);

    /**
     * 更新供应商
     *
     * @param supplier 供应商实体
     */
    void updateSupplier(Supplier supplier);

    /**
     * 删除供应商
     *
     * @param supplierId 供应商ID
     */
    void deleteSupplier(Long supplierId);

    /**
     * 根据ID获取供应商
     *
     * @param supplierId 供应商ID
     * @return 供应商实体
     */
    Supplier getSupplierById(Long supplierId);

    /**
     * 评估供应商信用等级
     *
     * @param supplierId 供应商ID
     */
    void evaluateCreditLevel(Long supplierId);

    /**
     * 验证供应商是否有效
     *
     * @param supplierId 供应商ID
     * @return 是否有效
     */
    boolean isSupplierValid(Long supplierId);
}
