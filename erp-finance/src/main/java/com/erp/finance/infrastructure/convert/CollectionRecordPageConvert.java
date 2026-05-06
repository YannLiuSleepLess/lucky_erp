package com.erp.finance.infrastructure.convert;

import com.erp.finance.domain.dto.resp.CollectionRecordItemDTO;
import com.erp.finance.domain.entity.CollectionRecord;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 收款记录分页查询对象转换器
 * <p>负责收款记录实体与分页响应项DTO之间的转换，使用MapStruct实现高性能映射</p>
 *
 * @author ERP System
 * @since 1.0
 */
@Mapper
public interface CollectionRecordPageConvert {

    CollectionRecordPageConvert INSTANCE = Mappers.getMapper(CollectionRecordPageConvert.class);

    /**
     * 收款记录实体转分页响应项DTO
     *
     * @param collectionRecord 收款记录实体
     * @return 分页响应项DTO
     */
    @Mapping(target = "collectionNo", source = "collectionInfo.collectionNo")
    @Mapping(target = "collectionDate", source = "collectionInfo.collectionDate")
    @Mapping(target = "collectionAmount", source = "collectionInfo.collectionAmount")
    @Mapping(target = "collectionMethod", source = "collectionInfo.collectionMethod")
    @Mapping(target = "remark", source = "collectionInfo.remark")
    @Mapping(target = "receivableNo", ignore = true)
    @Mapping(target = "customerId", ignore = true)
    @Mapping(target = "customerName", ignore = true)
    CollectionRecordItemDTO toItemDTO(CollectionRecord collectionRecord);

    /**
     * 收款记录实体列表转分页响应项DTO列表
     *
     * @param collectionRecordList 收款记录实体列表
     * @return 分页响应项DTO列表
     */
    List<CollectionRecordItemDTO> toItemListDTO(List<CollectionRecord> collectionRecordList);
}
