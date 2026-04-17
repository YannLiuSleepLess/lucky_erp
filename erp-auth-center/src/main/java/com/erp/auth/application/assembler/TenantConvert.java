package com.erp.auth.application.assembler;

import com.erp.auth.application.dto.TenantDTO;
import com.erp.auth.domain.entity.Tenant;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface TenantConvert {
    TenantConvert INSTANCE = Mappers.getMapper(TenantConvert.class);

    @Mapping(target = "tenantInfo", expression = "java(new TenantInfo(dto.getTenantCustomId(), dto.getTenantName(), dto.getTenantCode(), dto.getContact(), dto.getContactPhone()))")
    @Mapping(target = "status", source = "status")
    Tenant tenantDTOToEntity(TenantDTO dto);

    @Mapping(target = "tenantCustomId", source = "tenantInfo.tenantCustomId")
    @Mapping(target = "tenantName", source = "tenantInfo.tenantName")
    @Mapping(target = "tenantCode", source = "tenantInfo.tenantCode")
    @Mapping(target = "contact", source = "tenantInfo.contact")
    @Mapping(target = "contactPhone", source = "tenantInfo.contactPhone")
    @Mapping(target = "status", source = "status")
    TenantDTO tenantToDTO(Tenant tenant);
}
