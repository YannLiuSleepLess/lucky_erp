package com.erp.inventory.domain.repository;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.inventory.application.dto.req.InventoryPageQueryReqDTO;
import com.erp.inventory.domain.entity.Inventory;

import java.util.List;

public interface InventoryRepository {

    Inventory save(Inventory inventory);

    void update(Inventory inventory);

    void deleteById(Long id);

    Inventory findById(Long id);

    Inventory findByMaterialIdAndWarehouseId(Long materialId, Long warehouseId);

    List<Inventory> findByMaterialId(Long materialId);

    List<Inventory> findByWarehouseId(Long warehouseId);

    List<Inventory> findByTenantId(Long tenantId);

    List<Inventory> findAll();

    /**
     * 分页查询库存
     * 支持多条件组合查询（物料ID、仓库ID、库存状态、批次号）
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 库存分页数据
     */
    IPage<Inventory> pageQuery(InventoryPageQueryReqDTO queryReqDTO);
}
