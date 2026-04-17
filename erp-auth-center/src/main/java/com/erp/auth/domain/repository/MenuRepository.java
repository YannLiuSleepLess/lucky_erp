package com.erp.auth.domain.repository;

import com.erp.auth.domain.entity.Menu;

import java.util.List;

public interface MenuRepository {
    Menu save(Menu menu);

    void deleteById(Long id);

    Menu findById(Long id);

    List<Menu> findByParentId(Long parentId);

    List<Menu> findAll();

    List<Menu> findByTenantId(Long tenantId);
}