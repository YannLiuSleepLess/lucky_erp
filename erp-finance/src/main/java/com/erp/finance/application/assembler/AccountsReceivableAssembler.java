package com.erp.finance.application.assembler;

import com.erp.finance.domain.dto.AccountsReceivableDTO;
import com.erp.finance.domain.dto.CollectionRecordDTO;
import com.erp.finance.domain.entity.AccountsReceivable;
import com.erp.finance.domain.entity.CollectionRecord;
import com.erp.finance.domain.entity.valueObject.ReceivableInfo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 应收账款对象转换器
 * <p>负责应收账款实体与DTO之间的相互转换，使用MapStruct实现高性能映射</p>
 *
 * @author ERP System
 * @since 1.0
 */
@Mapper(uses = CollectionRecordAssembler.class)
public interface AccountsReceivableAssembler {

    AccountsReceivableAssembler INSTANCE = Mappers.getMapper(AccountsReceivableAssembler.class);

    @Mapping(target = "receivableNo", source = "receivableInfo.receivableNo")
    @Mapping(target = "saleOrderId", source = "receivableInfo.saleOrderId")
    @Mapping(target = "saleOrderNo", source = "receivableInfo.saleOrderNo")
    @Mapping(target = "customerId", source = "receivableInfo.customerId")
    @Mapping(target = "customerName", source = "receivableInfo.customerName")
    @Mapping(target = "receivableAmount", source = "receivableInfo.receivableAmount")
    @Mapping(target = "collectedAmount", source = "receivableInfo.collectedAmount")
    @Mapping(target = "uncollectedAmount", source = "receivableInfo.uncollectedAmount")
    @Mapping(target = "dueDate", source = "receivableInfo.dueDate")
    @Mapping(target = "status", source = "receivableInfo.status")
    @Mapping(target = "createTime", source = "createTime")
    @Mapping(target = "updateTime", source = "updateTime")
    @Mapping(target = "collectionRecords", source = "collectionRecords", qualifiedByName = "toCollectionRecordDTOList")
    AccountsReceivableDTO toDTO(AccountsReceivable accountsReceivable);

    @Mapping(target = "receivableInfo", source = ".", qualifiedByName = "toReceivableInfo")
    @Mapping(target = "collectionRecords", source = "collectionRecords", qualifiedByName = "toCollectionRecordList")
    AccountsReceivable toEntity(AccountsReceivableDTO accountsReceivableDTO);

    @Named("toReceivableInfo")
    default ReceivableInfo toReceivableInfo(AccountsReceivableDTO dto) {
        return new ReceivableInfo(
                dto.getReceivableNo(),
                dto.getSaleOrderId(),
                dto.getCustomerId(),
                dto.getCustomerName(),
                dto.getSaleOrderNo(),
                dto.getReceivableAmount(),
                dto.getCollectedAmount(),
                dto.getUncollectedAmount(),
                dto.getDueDate(),
                dto.getStatus()
        );
    }

    @Named("toCollectionRecordDTOList")
    default List<CollectionRecordDTO> toCollectionRecordDTOList(List<CollectionRecord> collectionRecords) {
        if (collectionRecords == null) {
            return null;
        }
        return collectionRecords.stream().map(CollectionRecordAssembler.INSTANCE::toDTO).toList();
    }

    @Named("toCollectionRecordList")
    default List<CollectionRecord> toCollectionRecordList(List<CollectionRecordDTO> collectionRecordDTOs) {
        if (collectionRecordDTOs == null) {
            return null;
        }
        return collectionRecordDTOs.stream().map(CollectionRecordAssembler.INSTANCE::toEntity).toList();
    }
}
