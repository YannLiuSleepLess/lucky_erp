package com.erp.basic.application.assembler;

import com.erp.basic.domain.dto.MaterialReqDTO;
import com.erp.basic.domain.dto.MaterialRespDTO;
import com.erp.basic.domain.dto.resp.MaterialSimpleRespDTO;
import com.erp.basic.domain.entity.Material;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface MaterialConvert {
    MaterialConvert INSTANCE = Mappers.getMapper(MaterialConvert.class);

    @Mappings({
            @Mapping(target = "tenantId", source = "tenantId"),
            @Mapping(target = "materialInfo.materialName", source = "materialReqDTO.materialName"),
            @Mapping(target = "materialInfo.materialCode", source = "materialReqDTO.materialCode"),
            @Mapping(target = "materialInfo.spec", source = "materialReqDTO.spec"),
            @Mapping(target = "materialInfo.unit", source = "materialReqDTO.unit"),
            @Mapping(target = "materialInfo.price", source = "materialReqDTO.price"),
            @Mapping(target = "materialInfo.category", source = "materialReqDTO.category"),
            @Mapping(target = "materialInfo.brand", source = "materialReqDTO.brand"),
            @Mapping(target = "materialInfo.purchaseReferencePrice", source = "materialReqDTO.purchaseReferencePrice"),
            @Mapping(target = "materialInfo.saleReferencePrice", source = "materialReqDTO.saleReferencePrice"),
            @Mapping(target = "materialInfo.remark", source = "materialReqDTO.remark")
    })
    Material materialReqDTOToEntityConvert(MaterialReqDTO materialReqDTO);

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
            @Mapping(target = "status", source = "status"),
            @Mapping(target = "supplierRelations", source = "supplierRelations")
    })
    MaterialRespDTO materialToDTO(Material material);

    /**
     * 物料实体转简化DTO（用于批量查询缓存）
     */
    @Mappings({
            @Mapping(target = "id", source = "id"),
            @Mapping(target = "materialName", source = "materialInfo.materialName"),
            @Mapping(target = "materialCode", source = "materialInfo.materialCode"),
            @Mapping(target = "spec", source = "materialInfo.spec"),
            @Mapping(target = "unit", source = "materialInfo.unit")
    })
    MaterialSimpleRespDTO materialToSimpleDTO(Material material);

}
