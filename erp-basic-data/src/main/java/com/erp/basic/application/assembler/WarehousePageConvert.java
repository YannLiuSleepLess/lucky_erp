package com.erp.basic.application.assembler;

import com.erp.basic.application.dto.WarehouseItemDTO;
import com.erp.basic.domain.entity.Warehouse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 仓库分页响应转换器
 * 用于将Warehouse领域实体转换为分页响应DTO
 *
 * @author ERP Team
 */
@Mapper
public interface WarehousePageConvert {
    WarehousePageConvert INSTANCE = Mappers.getMapper(WarehousePageConvert.class);

    /**
     * 将Warehouse实体列表转换为分页响应项DTO列表
     *
     * @param warehouses 仓库实体列表
     * @return 仓库分页响应项DTO列表
     */
    List<WarehouseItemDTO> warehouseListToItemDTOList(List<Warehouse> warehouses);

    /**
     * 将单个Warehouse实体转换为分页响应项DTO
     *
     * @param warehouse 仓库实体
     * @return 仓库分页响应项DTO
     */
    @Mapping(target = "warehouseName", source = "warehouseInfo.warehouseName")
    @Mapping(target = "warehouseCode", source = "warehouseInfo.warehouseCode")
    @Mapping(target = "region", source = "warehouseInfo.region")
    @Mapping(target = "address", source = "warehouseInfo.address")
    @Mapping(target = "manager", source = "warehouseInfo.manager")
    @Mapping(target = "contactPhone", source = "warehouseInfo.contactPhone")
    @Mapping(target = "storageCapacity", source = "warehouseInfo.storageCapacity")
    @Mapping(target = "allowNegativeInventory", source = "warehouseInfo.allowNegativeInventory")
    @Mapping(target = "status", source = "status")
    WarehouseItemDTO warehouseToItemDTO(Warehouse warehouse);
}
