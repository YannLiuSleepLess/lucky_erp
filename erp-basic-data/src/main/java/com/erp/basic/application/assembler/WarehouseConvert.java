package com.erp.basic.application.assembler;

import com.erp.basic.application.dto.WarehouseReqDTO;
import com.erp.basic.application.dto.WarehouseRespDTO;
import com.erp.basic.domain.entity.Warehouse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface WarehouseConvert {
    WarehouseConvert INSTANCE = Mappers.getMapper(WarehouseConvert.class);

    @Mappings({
            @Mapping(target = "tenantId", source = "tenantId"),
            @Mapping(target = "warehouseInfo.warehouseName", source = "warehouseReqDTO.warehouseName"),
            @Mapping(target = "warehouseInfo.warehouseCode", source = "warehouseReqDTO.warehouseCode"),
            @Mapping(target = "warehouseInfo.region", source = "warehouseReqDTO.region"),
            @Mapping(target = "warehouseInfo.address", source = "warehouseReqDTO.address"),
            @Mapping(target = "warehouseInfo.manager", source = "warehouseReqDTO.manager"),
            @Mapping(target = "warehouseInfo.contactPhone", source = "warehouseReqDTO.contactPhone"),
            @Mapping(target = "warehouseInfo.storageCapacity", source = "warehouseReqDTO.storageCapacity"),
            @Mapping(target = "warehouseInfo.allowNegativeInventory", source = "warehouseReqDTO.allowNegativeInventory"),
            @Mapping(target = "status", source = "warehouseReqDTO.status")
    })
    Warehouse warehouseReqDTOToEntityConvert(WarehouseReqDTO warehouseReqDTO);

    @Mappings({
            @Mapping(target = "tenantId", source = "tenantId"),
            @Mapping(target = "warehouseName", source = "warehouseInfo.warehouseName"),
            @Mapping(target = "warehouseCode", source = "warehouseInfo.warehouseCode"),
            @Mapping(target = "region", source = "warehouseInfo.region"),
            @Mapping(target = "address", source = "warehouseInfo.address"),
            @Mapping(target = "manager", source = "warehouseInfo.manager"),
            @Mapping(target = "contactPhone", source = "warehouseInfo.contactPhone"),
            @Mapping(target = "storageCapacity", source = "warehouseInfo.storageCapacity"),
            @Mapping(target = "allowNegativeInventory", source = "warehouseInfo.allowNegativeInventory"),
            @Mapping(target = "status", source = "status")
    })
    WarehouseRespDTO warehouseToDTO(Warehouse warehouse);
}
