package com.erp.basic.infrastructure.convert;

import com.erp.basic.domain.entity.MaterialSupplierRelation;
import com.erp.basic.infrastructure.po.MaterialSupplierRelationPO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 物料供应商关系转换器
 */
@Mapper(componentModel = "spring")
public interface MaterialSupplierRelationPoConvert {
    MaterialSupplierRelationPoConvert INSTANCE = Mappers.getMapper(MaterialSupplierRelationPoConvert.class);

    /**
     * PO转实体
     */
    MaterialSupplierRelation poToEntity(MaterialSupplierRelationPO po);

    /**
     * 实体转PO
     */
    MaterialSupplierRelationPO entityToPo(MaterialSupplierRelation entity);

    /**
     * PO列表转实体列表
     */
    List<MaterialSupplierRelation> poListToEntityList(List<MaterialSupplierRelationPO> poList);

    /**
     * 实体列表转PO列表
     */
    List<MaterialSupplierRelationPO> entityListToPoList(List<MaterialSupplierRelation> entityList);
}
