package com.erp.basic.infrastructure.convert;

import com.erp.basic.domain.entity.Material;
import com.erp.basic.infrastructure.po.MaterialPO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface MaterialPoConvert {
    MaterialPoConvert INSTANCE = Mappers.getMapper(MaterialPoConvert.class);

    @Mappings({
            @Mapping(target = "tenantId", source = "tenantId"),
            @Mapping(target = "materialInfo.materialName", source = "materialName"),
            @Mapping(target = "materialInfo.materialCode", source = "materialCode"),
            @Mapping(target = "materialInfo.spec", source = "spec"),
            @Mapping(target = "materialInfo.unit", source = "unit"),
            @Mapping(target = "materialInfo.price", source = "price"),
            @Mapping(target = "materialInfo.category", source = "category"),
            @Mapping(target = "materialInfo.brand", source = "brand"),
            @Mapping(target = "materialInfo.purchaseReferencePrice", source = "purchaseReferencePrice"),
            @Mapping(target = "materialInfo.saleReferencePrice", source = "saleReferencePrice"),
            @Mapping(target = "materialInfo.remark", source = "remark"),
            @Mapping(target = "status", source = "status")
    })
    Material materialPOToEntity(MaterialPO materialPO);

    @Mappings({
            @Mapping(target = "tenantId", source = "tenantId"),
            @Mapping(target = "materialName", source = "materialInfo.materialName"),
            @Mapping(target = "materialCode", source = "materialInfo.materialCode"),
            @Mapping(target = "spec", source = "materialInfo.spec"),
            @Mapping(target = "unit", source = "materialInfo.unit"),
            @Mapping(target = "price", source = "materialInfo.price"),
            @Mapping(target = "category", source = "materialInfo.category"),
            @Mapping(target = "brand", source = "materialInfo.brand"),
            @Mapping(target = "purchaseReferencePrice", source = "materialInfo.purchaseReferencePrice"),
            @Mapping(target = "saleReferencePrice", source = "materialInfo.saleReferencePrice"),
            @Mapping(target = "remark", source = "materialInfo.remark"),
            @Mapping(target = "status", source = "status")
    })
    MaterialPO materialToPO(Material material);
}
