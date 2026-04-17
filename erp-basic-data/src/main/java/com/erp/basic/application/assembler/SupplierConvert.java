package com.erp.basic.application.assembler;

import com.erp.basic.application.dto.SupplierReqDTO;
import com.erp.basic.application.dto.SupplierRespDTO;
import com.erp.basic.domain.entity.Supplier;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface SupplierConvert {
    SupplierConvert INSTANCE = Mappers.getMapper(SupplierConvert.class);

    @Mappings({
            @Mapping(target = "tenantId", source = "tenantId"),
            @Mapping(target = "supplierInfo.supplierName", source = "supplierReqDTO.supplierName"),
            @Mapping(target = "supplierInfo.supplierCode", source = "supplierReqDTO.supplierCode"),
            @Mapping(target = "supplierInfo.mainCategory", source = "supplierReqDTO.mainCategory"),
            @Mapping(target = "supplierInfo.settlementMethod", source = "supplierReqDTO.settlementMethod"),
            @Mapping(target = "supplierInfo.supplyCycle", source = "supplierReqDTO.supplyCycle"),
            @Mapping(target = "supplierInfo.taxpayerType", source = "supplierReqDTO.taxpayerType"),
            @Mapping(target = "supplierInfo.contactPerson", source = "supplierReqDTO.contactPerson"),
            @Mapping(target = "supplierInfo.contactPhone", source = "supplierReqDTO.contactPhone"),
            @Mapping(target = "supplierInfo.address", source = "supplierReqDTO.address"),
            @Mapping(target = "supplierInfo.creditRating", source = "supplierReqDTO.creditRating"),
            @Mapping(target = "supplierInfo.unifiedSocialCreditCode", source = "supplierReqDTO.unifiedSocialCreditCode")
    })
    Supplier supplierReqDTOToEntityConvert(SupplierReqDTO supplierReqDTO);

    @Mappings({
            @Mapping(target = "tenantId", source = "tenantId"),
            @Mapping(target = "supplierName", source = "supplierInfo.supplierName"),
            @Mapping(target = "supplierCode", source = "supplierInfo.supplierCode"),
            @Mapping(target = "mainCategory", source = "supplierInfo.mainCategory"),
            @Mapping(target = "settlementMethod", source = "supplierInfo.settlementMethod"),
            @Mapping(target = "supplyCycle", source = "supplierInfo.supplyCycle"),
            @Mapping(target = "taxpayerType", source = "supplierInfo.taxpayerType"),
            @Mapping(target = "contactPerson", source = "supplierInfo.contactPerson"),
            @Mapping(target = "contactPhone", source = "supplierInfo.contactPhone"),
            @Mapping(target = "address", source = "supplierInfo.address"),
            @Mapping(target = "creditRating", source = "supplierInfo.creditRating"),
            @Mapping(target = "unifiedSocialCreditCode", source = "supplierInfo.unifiedSocialCreditCode")
    })
    SupplierRespDTO supplierToDTO(Supplier supplier);
}
