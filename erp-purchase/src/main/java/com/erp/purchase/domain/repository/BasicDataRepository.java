package com.erp.purchase.domain.repository;

import com.erp.purchase.domain.dto.DefaultSupplierInfoDTO;
import com.erp.purchase.domain.dto.MaterialInfoDTO;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 基础数据仓储接口
 * <p>封装对basic-data服务的远程访问</p>
 *
 * @author ERP Team
 */
public interface BasicDataRepository {

    /**
     * 查询物料的默认供应商ID
     *
     * @param materialId 物料ID
     * @return 默认供应商ID,未配置则返回null
     */
    Long getDefaultSupplierId(Long materialId);

    /**
     * 查询物料对指定供应商的供应价格
     *
     * @param materialId 物料ID
     * @param supplierId 供应商ID
     * @return 供应价格,未配置则返回null
     */
    BigDecimal getSupplyPrice(Long materialId, Long supplierId);

    /**
     * 批量校验物料-供应商关系
     *
     * @param materialIds 物料ID列表
     * @param supplierId  供应商ID
     * @return 无效的物料ID列表,全部有效则返回空列表
     */
    List<Long> validateMaterialSupplier(List<Long> materialIds, Long supplierId);

    /**
     * 批量查询物料信息
     *
     * @param materialIds 物料ID列表
     * @return Map<物料ID, 物料信息>,包含物料编码、名称、规格、单位等
     */
    Map<Long, MaterialInfoDTO> batchQueryMaterials(List<Long> materialIds);

    /**
     * 批量查询物料的默认供应信息
     * <p>使用SQL联表查询，一次性获取多个物料的默认供应商信息</p>
     *
     * @param materialIds 物料ID列表
     * @return Map<物料ID, 默认供应信息>
     */
    Map<Long, DefaultSupplierInfoDTO> batchGetDefaultSupplierInfo(List<Long> materialIds);

    /**
     * 查询供应商名称
     *
     * @param supplierId 供应商ID
     * @return 供应商名称,未找到则返回null
     */
    String getSupplierName(Long supplierId);

    /**
     * 查询仓库名称
     *
     * @param warehouseId 仓库ID
     * @return 仓库名称,未找到则返回null
     */
    String getWarehouseName(Long warehouseId);
}
