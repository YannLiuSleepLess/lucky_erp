package com.erp.auth.domain.service;

import com.erp.auth.domain.entity.Tenant;

import java.util.List;

public interface TenantDomainService {
    Tenant createTenant(Tenant tenant);

    Tenant updateTenant(Tenant tenant);

    void deleteTenant(Long id);

    Tenant getTenantById(Long id);

    Tenant getTenantByCode(String code);

    Tenant getTenantByCustomId(String customId);

    List<Tenant> getTenantsByStatus(Integer status);

    List<Tenant> getAllTenants();

    Long getCurrentTenant();

    void setCurrentTenant(Long tenantId);

    void clearCurrentTenant();

    void enableTenant(Long id);

    void disableTenant(Long id);
}
