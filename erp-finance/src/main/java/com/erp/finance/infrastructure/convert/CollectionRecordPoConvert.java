package com.erp.finance.infrastructure.convert;

import com.erp.finance.domain.entity.CollectionRecord;
import com.erp.finance.infrastructure.po.CollectionRecordPO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper
public interface CollectionRecordPoConvert {

    CollectionRecordPoConvert INSTANCE = Mappers.getMapper(CollectionRecordPoConvert.class);

    @Mapping(target = "collectionNo", source = "collectionInfo.collectionNo")
    @Mapping(target = "collectionDate", source = "collectionInfo.collectionDate")
    @Mapping(target = "collectionAmount", source = "collectionInfo.collectionAmount")
    @Mapping(target = "collectionMethod", source = "collectionInfo.collectionMethod")
    @Mapping(target = "remark", source = "collectionInfo.remark")
    CollectionRecordPO toPO(CollectionRecord collectionRecord);

    @Mapping(target = "collectionInfo.collectionNo", source = "collectionNo")
    @Mapping(target = "collectionInfo.collectionDate", source = "collectionDate")
    @Mapping(target = "collectionInfo.collectionAmount", source = "collectionAmount")
    @Mapping(target = "collectionInfo.collectionMethod", source = "collectionMethod")
    @Mapping(target = "collectionInfo.remark", source = "remark")
    CollectionRecord toEntity(CollectionRecordPO po);
}
