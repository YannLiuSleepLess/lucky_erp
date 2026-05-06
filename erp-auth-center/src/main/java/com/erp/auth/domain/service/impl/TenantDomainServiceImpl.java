package com.erp.auth.domain.service.impl;

import com.erp.auth.domain.entity.Tenant;
import com.erp.auth.domain.repository.TenantRepository;
import com.erp.auth.domain.service.TenantDomainService;
import com.erp.auth.exception.AuthErrorCodeEnum;
import com.erp.common.exception.BusinessException;
import com.erp.common.tenant.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 租户领域服务
 * 负责租户的创建、修改、删除、查询，租户状态管理
 *
 * @author ERP Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TenantDomainServiceImpl implements TenantDomainService {

    private final TenantRepository tenantRepository;

    /**
     * 创建租户
     *
     * @param tenant 租户实体
     * @return 创建后的租户
     */
    @Override
    public Tenant createTenant(Tenant tenant) {
        log.info("创建租户: {}", tenant);
        // 检查租户代码是否已存在
        if (tenantRepository.findByCode(tenant.getTenantInfo().getTenantCode()) != null) {
            log.error("租户代码已存在: {}", tenant.getTenantInfo().getTenantCode());
            throw new BusinessException(AuthErrorCodeEnum.TENANT_EXIST);
        }
        Tenant createdTenant = tenantRepository.save(tenant);
        log.info("创建租户成功，ID: {}", createdTenant.getId());
        return createdTenant;
    }

    /**
     * 更新租户
     *
     * @param tenant 租户实体
     * @return 更新后的租户
     */
    @Override
    public Tenant updateTenant(Tenant tenant) {
        log.info("更新租户: {}", tenant);
        Tenant existingTenant = tenantRepository.findById(tenant.getId());
        if (existingTenant == null) {
            log.error("租户不存在，ID: {}", tenant.getId());
            throw new BusinessException(AuthErrorCodeEnum.TENANT_NOT_FOUND);
        }
        // 检查租户代码是否被其他租户使用
        Tenant tenantByCode = tenantRepository.findByCode(tenant.getTenantInfo().getTenantCode());
        if (tenantByCode != null && !tenantByCode.getId().equals(tenant.getId())) {
            log.error("租户代码已被使用: {}", tenant.getTenantInfo().getTenantCode());
            throw new BusinessException(AuthErrorCodeEnum.TENANT_EXIST);
        }
        Tenant updatedTenant = tenantRepository.save(tenant);
        log.info("更新租户成功，ID: {}", updatedTenant.getId());
        return updatedTenant;
    }

    /**
     * 删除租户
     *
     * @param id 租户ID
     */
    @Override
    public void deleteTenant(Long id) {
        log.info("删除租户，ID: {}", id);
        Tenant tenant = tenantRepository.findById(id);
        if (tenant == null) {
            log.error("租户不存在，ID: {}", id);
            throw new BusinessException(AuthErrorCodeEnum.TENANT_NOT_FOUND);
        }
        tenantRepository.deleteById(id);
        log.info("删除租户成功，ID: {}", id);
    }

    /**
     * 根据ID获取租户
     *
     * @param id 租户ID
     * @return 租户实体
     */
    @Override
    public Tenant getTenantById(Long id) {
        log.info("根据ID获取租户，ID: {}", id);
        return tenantRepository.findById(id);
    }

    /**
     * 根据代码获取租户
     *
     * @param code 租户代码
     * @return 租户实体
     */
    @Override
    public Tenant getTenantByCode(String code) {
        log.info("根据代码获取租户，代码: {}", code);
        return tenantRepository.findByCode(code);
    }

    /**
     * 根据自定义ID获取租户
     *
     * @param customId 租户自定义ID
     * @return 租户实体
     */
    @Override
    public Tenant getTenantByCustomId(String customId) {
        log.info("根据自定义ID获取租户，自定义ID: {}", customId);
        return tenantRepository.findByCustomId(customId);
    }

    /**
     * 根据状态获取租户列表
     *
     * @param status 租户状态
     * @return 租户列表
     */
    @Override
    public List<Tenant> getTenantsByStatus(Integer status) {
        log.info("根据状态获取租户列表，状态: {}", status);
        return tenantRepository.findByStatus(status);
    }

    /**
     * 获取所有租户
     *
     * @return 租户列表
     */
    @Override
    public List<Tenant> getAllTenants() {
        log.info("获取所有租户");
        return tenantRepository.findAll();
    }

    /**
     * 获取当前租户
     *
     * @return 租户ID
     */
    @Override
    public Long getCurrentTenant() {
        Long tenantId = TenantContextHolder.getTenantId();
        log.info("获取当前租户，ID: {}", tenantId);
        return tenantId;
    }

    /**
     * 设置当前租户
     *
     * @param tenantId 租户ID
     */
    @Override
    public void setCurrentTenant(Long tenantId) {
        log.info("设置当前租户，ID: {}", tenantId);
        TenantContextHolder.setTenantId(tenantId);
    }

    /**
     * 清除当前租户
     */
    @Override
    public void clearCurrentTenant() {
        log.info("清除当前租户");
        TenantContextHolder.clear();
    }

    /**
     * 启用租户
     *
     * @param id 租户ID
     */
    @Override
    public void enableTenant(Long id) {
        log.info("启用租户，ID: {}", id);
        Tenant tenant = tenantRepository.findById(id);
        if (tenant == null) {
            log.error("租户不存在，ID: {}", id);
            throw new BusinessException(AuthErrorCodeEnum.TENANT_NOT_FOUND);
        }
        // 调用领域实体的业务方法
        tenant.enable();
        tenantRepository.save(tenant);
        log.info("租户启用成功，ID: {}", id);
    }

    /**
     * 禁用租户
     *
     * @param id 租户ID
     */
    @Override
    public void disableTenant(Long id) {
        log.info("禁用租户，ID: {}", id);
        Tenant tenant = tenantRepository.findById(id);
        if (tenant == null) {
            log.error("租户不存在，ID: {}", id);
            throw new BusinessException(AuthErrorCodeEnum.TENANT_NOT_FOUND);
        }
        // 调用领域实体的业务方法
        tenant.disable();
        tenantRepository.save(tenant);
        log.info("租户禁用成功，ID: {}", id);
    }
}
