package com.erp.basic.application.assembler;

import com.erp.basic.application.dto.MaterialItemDTO;
import com.erp.basic.domain.entity.Material;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 物料分页响应转换器
 * 用于将Material领域实体转换为分页响应DTO（不包含关联的分类信息）
 *
 * @author ERP Team
 */
@Mapper
public interface MaterialPageConvert {
    MaterialPageConvert INSTANCE = Mappers.getMapper(MaterialPageConvert.class);

    /**
     * 将Material实体列表转换为分页响应项DTO列表
     *
     * @param materials 物料实体列表
     * @return 物料分页响应项DTO列表
     */
    List<MaterialItemDTO> materialListToItemDTOList(List<Material> materials);

    /**
     * 将单个Material实体转换为分页响应项DTO
     *
     * @param material 物料实体
     * @return 物料分页响应项DTO
     */
    @Mapping(target = "materialName", source = "materialInfo.materialName")
    @Mapping(target = "materialCode", source = "materialInfo.materialCode")
    @Mapping(target = "spec", source = "materialInfo.spec")
    @Mapping(target = "unit", source = "materialInfo.unit")
    @Mapping(target = "price", source = "materialInfo.price")
    @Mapping(target = "category", source = "materialInfo.category")
    @Mapping(target = "brand", source = "materialInfo.brand")
    @Mapping(target = "purchaseReferencePrice", source = "materialInfo.purchaseReferencePrice")
    @Mapping(target = "saleReferencePrice", source = "materialInfo.saleReferencePrice")
    @Mapping(target = "remark", source = "materialInfo.remark")
    @Mapping(target = "status", source = "status")
    @Mapping(target = "createTime", source = "createTime")
    MaterialItemDTO materialToItemDTO(Material material);
}
