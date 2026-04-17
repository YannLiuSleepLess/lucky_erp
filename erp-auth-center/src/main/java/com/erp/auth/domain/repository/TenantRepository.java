package com.erp.auth.domain.repository;

import com.erp.auth.domain.entity.Tenant;
import com.erp.auth.domain.entity.valueobject.TenantUserValidationResult;

import java.util.List;

/**
 * 租户仓储接口
 * 定义租户聚合根的数据操作能力
 */
public interface TenantRepository {
    /**
     * 保存租户
     *
     * @param tenant 租户实体
     * @return 保存后的租户
     */
    Tenant save(Tenant tenant);

    /**
     * 根据ID删除租户
     *
     * @param id 租户ID
     */
    void deleteById(Long id);

    /**
     * 根据ID查找租户
     *
     * @param id 租户ID
     * @return 租户实体
     */
    Tenant findById(Long id);

    /**
     * 根据租户代码查找租户
     *
     * @param code 租户代码
     * @return 租户实体
     */
    Tenant findByCode(String code);

    /**
     * 根据租户自定义ID查找租户
     *
     * @param tenantCustomId 租户自定义ID
     * @return 租户实体
     */
    Tenant findByCustomId(String tenantCustomId);

    /**
     * 根据状态查找租户
     *
     * @param status 租户状态
     * @return 租户列表
     */
    List<Tenant> findByStatus(Integer status);

    /**
     * 查找所有租户
     *
     * @return 租户列表
     */
    List<Tenant> findAll();

    /**
     * 联合验证租户和用户
     * 单次查询完成：租户是否存在、租户是否启用、用户是否存在、用户是否属于该租户
     *
     * @param userId   用户ID
     * @param tenantId 租户ID
     * @return 验证结果，如果验证失败则返回 null 或部分字段为 null
     */
    TenantUserValidationResult validateTenantAndUser(Long userId, Long tenantId);
}
