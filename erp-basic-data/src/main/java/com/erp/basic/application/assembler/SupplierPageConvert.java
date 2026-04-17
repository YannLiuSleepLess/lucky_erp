package com.erp.basic.application.assembler;

import com.erp.basic.application.dto.SupplierItemDTO;
import com.erp.basic.domain.entity.Supplier;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 供应商分页响应转换器
 * 用于将Supplier领域实体转换为分页响应DTO
 *
 * @author ERP Team
 */
@Mapper
public interface SupplierPageConvert {
    SupplierPageConvert INSTANCE = Mappers.getMapper(SupplierPageConvert.class);

    /**
     * 将Supplier实体列表转换为分页响应项DTO列表
     *
     * @param suppliers 供应商实体列表
     * @return 供应商分页响应项DTO列表
     */
    List<SupplierItemDTO> supplierListToItemDTOList(List<Supplier> suppliers);

    /**
     * 将单个Supplier实体转换为分页响应项DTO
     *
     * @param supplier 供应商实体
     * @return 供应商分页响应项DTO
     */
    @Mapping(target = "supplierName", source = "supplierInfo.supplierName")
    @Mapping(target = "supplierCode", source = "supplierInfo.supplierCode")
    @Mapping(target = "mainCategory", source = "supplierInfo.mainCategory")
    @Mapping(target = "settlementMethod", source = "supplierInfo.settlementMethod")
    @Mapping(target = "supplyCycle", source = "supplierInfo.supplyCycle")
    @Mapping(target = "taxpayerType", source = "supplierInfo.taxpayerType")
    @Mapping(target = "contactPerson", source = "supplierInfo.contactPerson")
    @Mapping(target = "contactPhone", source = "supplierInfo.contactPhone")
    @Mapping(target = "address", source = "supplierInfo.address")
    @Mapping(target = "creditRating", source = "supplierInfo.creditRating")
    @Mapping(target = "unifiedSocialCreditCode", source = "supplierInfo.unifiedSocialCreditCode")
    @Mapping(target = "status", source = "status")
    SupplierItemDTO supplierToItemDTO(Supplier supplier);
}
