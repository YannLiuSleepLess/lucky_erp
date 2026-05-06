package com.erp.inventory.domain.service;

import com.erp.inventory.domain.dto.MaterialInfoDTO;
import com.erp.inventory.domain.dto.WarehouseInfoDTO;
import com.erp.inventory.domain.entity.InventoryCheck;

import java.util.Map;

public interface InventoryCheckService {

    void executeCheck(InventoryCheck inventoryCheck);

    /**
     * 处理盘点差异（盘盈/盘亏）
     *
     * @param inventoryCheck 盘点单
     * @param materialMap    物料信息映射（用于填充库存冗余字段）
     * @param warehouseMap   仓库信息映射（用于填充库存冗余字段）
     */
    void handleDiff(InventoryCheck inventoryCheck,
                    Map<Long, MaterialInfoDTO> materialMap,
                    Map<Long, WarehouseInfoDTO> warehouseMap);
}
