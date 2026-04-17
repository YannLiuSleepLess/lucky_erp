package com.erp.basic.infrastructure.convert;

import com.erp.basic.domain.entity.Supplier;
import com.erp.basic.infrastructure.po.SupplierPO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface SupplierPoConvert {
    SupplierPoConvert INSTANCE = Mappers.getMapper(SupplierPoConvert.class);

    @Mappings({
            @Mapping(target = "tenantId", source = "tenantId"),
            @Mapping(target = "supplierInfo.supplierName", source = "supplierName"),
            @Mapping(target = "supplierInfo.supplierCode", source = "supplierCode"),
            @Mapping(target = "supplierInfo.mainCategory", source = "mainCategory"),
            @Mapping(target = "supplierInfo.settlementMethod", source = "settlementMethod"),
            @Mapping(target = "supplierInfo.supplyCycle", source = "supplyCycle"),
            @Mapping(target = "supplierInfo.taxpayerType", source = "taxpayerType"),
            @Mapping(target = "supplierInfo.contactPerson", source = "contactPerson"),
            @Mapping(target = "supplierInfo.contactPhone", source = "contactPhone"),
            @Mapping(target = "supplierInfo.address", source = "address"),
            @Mapping(target = "supplierInfo.creditRating", source = "creditRating"),
            @Mapping(target = "supplierInfo.unifiedSocialCreditCode", source = "unifiedSocialCreditCode"),
            @Mapping(target = "status", source = "status")
    })
    Supplier supplierPOToEntity(SupplierPO supplierPO);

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
            @Mapping(target = "unifiedSocialCreditCode", source = "supplierInfo.unifiedSocialCreditCode"),
            @Mapping(target = "status", source = "status")
    })
    SupplierPO supplierToPO(Supplier supplier);
}
