package com.erp.inventory.domain.repository;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.inventory.application.dto.req.InventoryCheckPageQueryReqDTO;
import com.erp.inventory.domain.entity.InventoryCheck;

import java.util.List;

public interface InventoryCheckRepository {

    InventoryCheck save(InventoryCheck inventoryCheck);

    void update(InventoryCheck inventoryCheck);

    void deleteById(Long id);

    InventoryCheck findById(Long id);

    List<InventoryCheck> findByWarehouseId(Long warehouseId);

    List<InventoryCheck> findByStatus(Integer status);

    List<InventoryCheck> findByTenantId(Long tenantId);

    List<InventoryCheck> findAll();

    /**
     * 分页查询盘点单
     * 支持多条件组合查询（盘点单号、仓库ID、状态、日期范围）
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 盘点单分页数据
     */
    IPage<InventoryCheck> pageQuery(InventoryCheckPageQueryReqDTO queryReqDTO);
}
