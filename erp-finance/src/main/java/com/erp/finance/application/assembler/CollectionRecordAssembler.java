package com.erp.finance.application.assembler;

import com.erp.finance.application.dto.CollectionRecordDTO;
import com.erp.finance.domain.entity.CollectionRecord;
import com.erp.finance.domain.entity.valueObject.CollectionInfo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

/**
 * 收款记录对象转换器
 * <p>负责收款记录实体与DTO之间的相互转换，使用MapStruct实现高性能映射</p>
 *
 * @author ERP System
 * @since 1.0
 */
@Mapper
public interface CollectionRecordAssembler {

    CollectionRecordAssembler INSTANCE = Mappers.getMapper(CollectionRecordAssembler.class);

    @Mapping(target = "collectionNo", source = "collectionInfo.collectionNo")
    @Mapping(target = "collectionDate", source = "collectionInfo.collectionDate")
    @Mapping(target = "collectionAmount", source = "collectionInfo.collectionAmount")
    @Mapping(target = "collectionMethod", source = "collectionInfo.collectionMethod")
    @Mapping(target = "remark", source = "collectionInfo.remark")
    CollectionRecordDTO toDTO(CollectionRecord collectionRecord);

    @Mapping(target = "collectionInfo", source = ".", qualifiedByName = "toCollectionInfo")
    CollectionRecord toEntity(CollectionRecordDTO collectionRecordDTO);

    @Named("toCollectionInfo")
    default CollectionInfo toCollectionInfo(CollectionRecordDTO dto) {
        return new CollectionInfo(
                dto.getCollectionNo(),
                dto.getCollectionDate(),
                dto.getCollectionAmount(),
                dto.getCollectionMethod(),
                dto.getRemark()
        );
    }
}
