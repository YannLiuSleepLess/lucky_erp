package com.erp.basic.infrastructure.convert;

import com.erp.basic.domain.entity.Warehouse;
import com.erp.basic.infrastructure.po.WarehousePO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface WarehousePoConvert {
    WarehousePoConvert INSTANCE = Mappers.getMapper(WarehousePoConvert.class);

    @Mappings({
            @Mapping(target = "tenantId", source = "tenantId"),
            @Mapping(target = "warehouseInfo.warehouseName", source = "warehouseName"),
            @Mapping(target = "warehouseInfo.warehouseCode", source = "warehouseCode"),
            @Mapping(target = "warehouseInfo.region", source = "region"),
            @Mapping(target = "warehouseInfo.address", source = "address"),
            @Mapping(target = "warehouseInfo.manager", source = "manager"),
            @Mapping(target = "warehouseInfo.contactPhone", source = "contactPhone"),
            @Mapping(target = "warehouseInfo.storageCapacity", source = "storageCapacity"),
            @Mapping(target = "warehouseInfo.allowNegativeInventory", source = "allowNegativeInventory"),
            @Mapping(target = "status", source = "status")
    })
    Warehouse warehousePOToEntity(WarehousePO warehousePO);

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
    WarehousePO warehouseToPO(Warehouse warehouse);
}
