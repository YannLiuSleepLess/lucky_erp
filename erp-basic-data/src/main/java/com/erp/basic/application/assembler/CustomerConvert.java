package com.erp.basic.application.assembler;

import com.erp.basic.application.dto.CustomerReqDTO;
import com.erp.basic.application.dto.CustomerRespDTO;
import com.erp.basic.domain.entity.Customer;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface CustomerConvert {
    CustomerConvert INSTANCE = Mappers.getMapper(CustomerConvert.class);

    @Mappings({
            @Mapping(target = "tenantId", source = "tenantId"),
            @Mapping(target = "customerInfo.customerName", source = "customerReqDTO.customerName"),
            @Mapping(target = "customerInfo.customerCode", source = "customerReqDTO.customerCode"),
            @Mapping(target = "customerInfo.industry", source = "customerReqDTO.industry"),
            @Mapping(target = "customerInfo.settlementMethod", source = "customerReqDTO.settlementMethod"),
            @Mapping(target = "customerInfo.reconciliationCycle", source = "customerReqDTO.reconciliationCycle"),
            @Mapping(target = "customerInfo.contactPerson", source = "customerReqDTO.contactPerson"),
            @Mapping(target = "customerInfo.contactPhone", source = "customerReqDTO.contactPhone"),
            @Mapping(target = "customerInfo.address", source = "customerReqDTO.address"),
            @Mapping(target = "customerInfo.remark", source = "customerReqDTO.remark"),
            @Mapping(target = "customerInfo.creditRating", source = "customerReqDTO.creditRating"),
            @Mapping(target = "customerInfo.unifiedSocialCreditCode", source = "customerReqDTO.unifiedSocialCreditCode")
    })
    Customer customerReqDTOToEntityConvert(CustomerReqDTO customerReqDTO);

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
            @Mapping(target = "unifiedSocialCreditCode", source = "customerInfo.unifiedSocialCreditCode")
    })
    CustomerRespDTO customerToDTO(Customer customer);
}
