package com.erp.basic.infrastructure.convert;

import com.erp.basic.domain.entity.Customer;
import com.erp.basic.infrastructure.po.CustomerPO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface CustomerPoConvert {
    CustomerPoConvert INSTANCE = Mappers.getMapper(CustomerPoConvert.class);

    @Mappings({
            @Mapping(target = "id", source = "id"),
            @Mapping(target = "tenantId", source = "tenantId"),
            @Mapping(target = "createTime", source = "createTime"),
            @Mapping(target = "updateTime", source = "updateTime"),
            @Mapping(target = "createdBy", source = "createdBy"),
            @Mapping(target = "updatedBy", source = "updatedBy"),
            @Mapping(target = "customerInfo.customerName", source = "customerName"),
            @Mapping(target = "customerInfo.customerCode", source = "customerCode"),
            @Mapping(target = "customerInfo.industry", source = "industry"),
            @Mapping(target = "customerInfo.settlementMethod", source = "settlementMethod"),
            @Mapping(target = "customerInfo.reconciliationCycle", source = "reconciliationCycle"),
            @Mapping(target = "customerInfo.contactPerson", source = "contactPerson"),
            @Mapping(target = "customerInfo.contactPhone", source = "contactPhone"),
            @Mapping(target = "customerInfo.address", source = "address"),
            @Mapping(target = "customerInfo.remark", source = "remark"),
            @Mapping(target = "customerInfo.creditRating", source = "creditRating"),
            @Mapping(target = "customerInfo.unifiedSocialCreditCode", source = "unifiedSocialCreditCode"),
            @Mapping(target = "status", source = "status")
    })
    Customer customerPOToEntity(CustomerPO customerPO);

    @Mappings({
            @Mapping(target = "tenantId", source = "tenantId"),
            @Mapping(target = "customerName", source = "customerInfo.customerName"),
            @Mapping(target = "customerCode", source = "customerInfo.customerCode"),
            @Mapping(target = "industry", source = "customerInfo.industry"),
            @Mapping(target = "settlementMethod", source = "customerInfo.settlementMethod"),
            @Mapping(target = "reconciliationCycle", source = "customerInfo.reconciliationCycle"),
            @Mapping(target = "contactPerson", source = "customerInfo.contactPerson"),
            @Mapping(target = "contactPhone", source = "customerInfo.contactPhone"),
            @Mapping(target = "address", source = "customerInfo.address"),
            @Mapping(target = "remark", source = "customerInfo.remark"),
            @Mapping(target = "creditRating", source = "customerInfo.creditRating"),
            @Mapping(target = "unifiedSocialCreditCode", source = "customerInfo.unifiedSocialCreditCode"),
            @Mapping(target = "status", source = "status")
    })
    CustomerPO customerToPO(Customer customer);
}
