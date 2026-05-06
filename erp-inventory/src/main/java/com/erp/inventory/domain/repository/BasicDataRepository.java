package com.erp.inventory.domain.repository;

import com.erp.inventory.domain.dto.MaterialInfoDTO;
import com.erp.inventory.domain.dto.WarehouseInfoDTO;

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
     * 批量查询物料信息
     *
     * @param materialIds 物料ID列表
     * @return Map<物料ID, 物料信息>,包含物料编码、名称、规格、单位等
     */
    Map<Long, MaterialInfoDTO> batchQueryMaterials(List<Long> materialIds);

    /**
     * 批量查询仓库信息
     *
     * @param warehouseIds 仓库ID列表
     * @return Map<仓库ID, 仓库信息>,包含仓库编码、名称等
     */
    Map<Long, WarehouseInfoDTO> batchQueryWarehouses(List<Long> warehouseIds);
}
