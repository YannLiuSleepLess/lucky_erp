package com.erp.inventory.domain.service;

import com.erp.inventory.domain.dto.MaterialInfoDTO;
import com.erp.inventory.domain.dto.WarehouseInfoDTO;
import com.erp.inventory.domain.entity.InboundOrder;
import com.erp.inventory.domain.entity.OutboundOrder;
import com.erp.inventory.domain.entity.TransferOrder;

import java.util.Map;

public interface InventoryChangeService {

    /**
     * 处理入库单库存变更
     *
     * @param inboundOrder 入库单
     * @param materialMap  物料信息映射（用于填充库存冗余字段）
     * @param warehouseMap 仓库信息映射（用于填充库存冗余字段）
     */
    void handleInbound(InboundOrder inboundOrder,
                       Map<Long, MaterialInfoDTO> materialMap,
                       Map<Long, WarehouseInfoDTO> warehouseMap);

    void handleOutbound(OutboundOrder outboundOrder);

    /**
     * 处理调拨单库存变更
     *
     * @param transferOrder      调拨单
     * @param materialMap        物料信息映射（用于填充库存冗余字段）
     * @param sourceWarehouseMap 源仓库信息映射
     * @param targetWarehouseMap 目标仓库信息映射
     */
    void handleTransfer(TransferOrder transferOrder,
                        Map<Long, MaterialInfoDTO> materialMap,
                        Map<Long, WarehouseInfoDTO> sourceWarehouseMap,
                        Map<Long, WarehouseInfoDTO> targetWarehouseMap);
}
