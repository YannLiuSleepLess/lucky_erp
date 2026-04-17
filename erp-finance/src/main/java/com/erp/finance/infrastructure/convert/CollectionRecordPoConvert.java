package com.erp.finance.infrastructure.convert;

import com.erp.finance.domain.entity.CollectionRecord;
import com.erp.finance.domain.entity.valueObject.CollectionInfo;
import com.erp.finance.infrastructure.po.CollectionRecordPO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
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

    @Mapping(target = "collectionInfo", source = ".", qualifiedByName = "toCollectionInfo")
    CollectionRecord toEntity(CollectionRecordPO po);

    @Named("toCollectionInfo")
    default CollectionInfo toCollectionInfo(CollectionRecordPO po) {
        return new CollectionInfo(
                po.getCollectionNo(),
                po.getCollectionDate(),
                po.getCollectionAmount(),
                po.getCollectionMethod(),
                po.getRemark()
        );
    }
}
