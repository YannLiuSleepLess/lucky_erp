package com.erp.basic.application.assembler;

import com.erp.basic.application.dto.CustomerItemDTO;
import com.erp.basic.domain.entity.Customer;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 客户分页响应转换器
 * 用于将Customer领域实体转换为分页响应DTO
 *
 * @author ERP Team
 */
@Mapper
public interface CustomerPageConvert {
    CustomerPageConvert INSTANCE = Mappers.getMapper(CustomerPageConvert.class);

    /**
     * 将Customer实体列表转换为分页响应项DTO列表
     *
     * @param customers 客户实体列表
     * @return 客户分页响应项DTO列表
     */
    List<CustomerItemDTO> customerListToItemDTOList(List<Customer> customers);

    /**
     * 将单个Customer实体转换为分页响应项DTO
     *
     * @param customer 客户实体
     * @return 客户分页响应项DTO
     */
    @Mapping(target = "id", source = "id")
    @Mapping(target = "customerName", source = "customerInfo.customerName")
    @Mapping(target = "customerCode", source = "customerInfo.customerCode")
    @Mapping(target = "industry", source = "customerInfo.industry")
    @Mapping(target = "settlementMethod", source = "customerInfo.settlementMethod")
    @Mapping(target = "reconciliationCycle", source = "customerInfo.reconciliationCycle")
    @Mapping(target = "contactPerson", source = "customerInfo.contactPerson")
    @Mapping(target = "contactPhone", source = "customerInfo.contactPhone")
    @Mapping(target = "address", source = "customerInfo.address")
    @Mapping(target = "remark", source = "customerInfo.remark")
    @Mapping(target = "creditRating", source = "customerInfo.creditRating")
    @Mapping(target = "unifiedSocialCreditCode", source = "customerInfo.unifiedSocialCreditCode")
    @Mapping(target = "status", source = "status")
    @Mapping(target = "createTime", source = "createTime")
    CustomerItemDTO customerToItemDTO(Customer customer);
}
