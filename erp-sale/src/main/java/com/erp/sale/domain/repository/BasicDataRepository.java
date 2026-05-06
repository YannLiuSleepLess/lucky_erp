package com.erp.sale.domain.repository;

import com.erp.sale.domain.dto.MaterialInfoDTO;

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
     * 查询客户名称
     *
     * @param customerId 客户ID
     * @return 客户名称，查询失败返回null
     */
    String getCustomerName(Long customerId);

    /**
     * 查询仓库名称
     *
     * @param warehouseId 仓库ID
     * @return 仓库名称，查询失败返回null
     */
    String getWarehouseName(Long warehouseId);

    /**
     * 批量查询物料信息
     *
     * @param materialIds 物料ID列表
     * @return Map<物料ID字符串, 物料信息>，查询失败返回null
     */
    Map<String, MaterialInfoDTO> batchQueryMaterials(List<Long> materialIds);
}
