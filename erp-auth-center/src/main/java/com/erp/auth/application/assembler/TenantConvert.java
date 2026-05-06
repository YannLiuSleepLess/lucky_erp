package com.erp.auth.application.assembler;

import com.erp.auth.domain.dto.TenantDTO;
import com.erp.auth.domain.entity.Tenant;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface TenantConvert {
    TenantConvert INSTANCE = Mappers.getMapper(TenantConvert.class);

    @Mappings({
            @Mapping(source = "tenantCustomId", target = "tenantInfo.tenantCustomId"),
            @Mapping(source = "tenantName", target = "tenantInfo.tenantName"),
            @Mapping(source = "tenantCode", target = "tenantInfo.tenantCode"),
            @Mapping(source = "contact", target = "tenantInfo.contact"),
            @Mapping(source = "contactPhone", target = "tenantInfo.contactPhone"),
            @Mapping(target = "status", source = "status")
    })
    Tenant tenantDTOToEntity(TenantDTO dto);

    @Mapping(target = "tenantCustomId", source = "tenantInfo.tenantCustomId")
    @Mapping(target = "tenantName", source = "tenantInfo.tenantName")
    @Mapping(target = "tenantCode", source = "tenantInfo.tenantCode")
    @Mapping(target = "contact", source = "tenantInfo.contact")
    @Mapping(target = "contactPhone", source = "tenantInfo.contactPhone")
    @Mapping(target = "status", source = "status")
    TenantDTO tenantToDTO(Tenant tenant);
}
