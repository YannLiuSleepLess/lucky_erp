package com.erp.auth.application.service;

import com.erp.auth.application.assembler.TenantConvert;
import com.erp.auth.application.dto.TenantDTO;
import com.erp.auth.domain.entity.Tenant;
import com.erp.auth.domain.service.TenantDomainService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 租户应用服务
 * 负责租户创建→信息校验→保存→初始化默认角色和菜单，租户修改、删除、查询流程
 *
 * @author ERP Team
 */
@Service
@RequiredArgsConstructor
public class TenantAppService {

    private static final Logger logger = LoggerFactory.getLogger(TenantAppService.class);

    private final TenantDomainService tenantDomainService;

    /**
     * 保存租户
     *
     * @param dto 租户DTO
     * @return 保存后的租户DTO
     */
    public TenantDTO save(TenantDTO dto) {
        logger.info("保存租户: {}", dto);
        Tenant tenant = TenantConvert.INSTANCE.tenantDTOToEntity(dto);
        if (tenant.getId() == null) {
            // 新增租户，设置创建时间
            logger.info("新增租户");
            tenant = tenantDomainService.createTenant(tenant);
        } else {
            // 更新租户
            logger.info("更新租户，ID: {}", tenant.getId());
            tenant = tenantDomainService.updateTenant(tenant);
        }
        TenantDTO result = TenantConvert.INSTANCE.tenantToDTO(tenant);
        logger.info("保存租户成功: {}", result);
        return result;
    }

    /**
     * 根据ID删除租户
     *
     * @param id 租户ID
     */
    public void deleteById(Long id) {
        logger.info("删除租户，ID: {}", id);
        tenantDomainService.deleteTenant(id);
        logger.info("删除租户成功，ID: {}", id);
    }

    /**
     * 根据ID查找租户
     *
     * @param id 租户ID
     * @return 租户DTO
     */
    public TenantDTO findById(Long id) {
        logger.info("查找租户，ID: {}", id);
        Tenant tenant = tenantDomainService.getTenantById(id);
        TenantDTO result = tenant != null ? TenantConvert.INSTANCE.tenantToDTO(tenant) : null;
        logger.info("查找租户结果: {}", result);
        return result;
    }

    /**
     * 根据代码查找租户
     *
     * @param code 租户代码
     * @return 租户DTO
     */
    public TenantDTO findByCode(String code) {
        logger.info("查找租户，代码: {}", code);
        Tenant tenant = tenantDomainService.getTenantByCode(code);
        TenantDTO result = tenant != null ? TenantConvert.INSTANCE.tenantToDTO(tenant) : null;
        logger.info("查找租户结果: {}", result);
        return result;
    }

    /**
     * 根据自定义ID查找租户
     *
     * @param customId 租户自定义ID
     * @return 租户DTO
     */
    public TenantDTO findByCustomId(String customId) {
        logger.info("查找租户，自定义ID: {}", customId);
        Tenant tenant = tenantDomainService.getTenantByCustomId(customId);
        TenantDTO result = tenant != null ? TenantConvert.INSTANCE.tenantToDTO(tenant) : null;
        logger.info("查找租户结果: {}", result);
        return result;
    }

    /**
     * 根据状态查找租户
     *
     * @param status 租户状态
     * @return 租户DTO列表
     */
    public List<TenantDTO> findByStatus(Integer status) {
        logger.info("查找租户，状态: {}", status);
        List<Tenant> tenants = tenantDomainService.getTenantsByStatus(status);
        List<TenantDTO> result = tenants.stream().map(TenantConvert.INSTANCE::tenantToDTO).collect(Collectors.toList());
        logger.info("查找租户数量: {}", result.size());
        return result;
    }

    /**
     * 查找所有租户
     *
     * @return 租户DTO列表
     */
    public List<TenantDTO> findAll() {
        logger.info("查找所有租户");
        List<Tenant> tenants = tenantDomainService.getAllTenants();
        List<TenantDTO> result = tenants.stream().map(TenantConvert.INSTANCE::tenantToDTO).collect(Collectors.toList());
        logger.info("查找租户数量: {}", result.size());
        return result;
    }

    /**
     * 设置当前租户
     *
     * @param tenantId 租户ID
     */
    public void setCurrentTenant(Long tenantId) {
        logger.info("设置当前租户，ID: {}", tenantId);
        tenantDomainService.setCurrentTenant(tenantId);
        logger.info("设置当前租户成功，ID: {}", tenantId);
    }

    /**
     * 获取当前租户
     *
     * @return 租户ID
     */
    public Long getCurrentTenant() {
        Long tenantId = tenantDomainService.getCurrentTenant();
        logger.info("获取当前租户，ID: {}", tenantId);
        return tenantId;
    }

    /**
     * 清除当前租户
     */
    public void clearCurrentTenant() {
        logger.info("清除当前租户");
        tenantDomainService.clearCurrentTenant();
        logger.info("清除当前租户成功");
    }

    /**
     * 启用租户
     *
     * @param id 租户ID
     */
    public void enableTenant(Long id) {
        logger.info("启用租户，ID: {}", id);
        tenantDomainService.enableTenant(id);
        logger.info("启用租户成功，ID: {}", id);
    }

    /**
     * 禁用租户
     *
     * @param id 租户ID
     */
    public void disableTenant(Long id) {
        logger.info("禁用租户，ID: {}", id);
        tenantDomainService.disableTenant(id);
        logger.info("禁用租户成功，ID: {}", id);
    }
}
