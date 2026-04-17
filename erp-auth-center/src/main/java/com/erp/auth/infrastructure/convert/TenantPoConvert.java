package com.erp.auth.infrastructure.convert;

import com.erp.auth.domain.entity.Tenant;
import com.erp.auth.infrastructure.po.TenantPO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper
public interface TenantPoConvert {
    TenantPoConvert INSTANCE = Mappers.getMapper(TenantPoConvert.class);

    @Mapping(source = "tenantCustomId", target = "tenantInfo.tenantCustomId")
    @Mapping(source = "tenantName", target = "tenantInfo.tenantName")
    @Mapping(source = "tenantCode", target = "tenantInfo.tenantCode")
    @Mapping(source = "contact", target = "tenantInfo.contact")
    @Mapping(source = "contactPhone", target = "tenantInfo.contactPhone")
    @Mapping(source = "status", target = "status")
    Tenant poToEntity(TenantPO po);

    @Mapping(target = "tenantCustomId", source = "tenantInfo.tenantCustomId")
    @Mapping(target = "tenantName", source = "tenantInfo.tenantName")
    @Mapping(target = "tenantCode", source = "tenantInfo.tenantCode")
    @Mapping(target = "contact", source = "tenantInfo.contact")
    @Mapping(target = "contactPhone", source = "tenantInfo.contactPhone")
    @Mapping(target = "status", source = "status")
    TenantPO entityToPo(Tenant tenant);
}
