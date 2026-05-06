package com.erp.auth.domain.repository;

import java.util.List;
import java.util.Optional;

/**
 * 用户权限缓存仓储接口
 * 管理用户权限的 Redis 缓存
 *
 * @author ERP Team
 */
public interface UserAuthCacheRepository {

    /**
     * 缓存用户权限
     *
     * @param userId        用户ID
     * @param tenantId      租户ID
     * @param permissions   权限列表
     * @param expireSeconds 过期时间（秒）
     */
    void cachePermissions(Long userId, Long tenantId, List<String> permissions, long expireSeconds);

    /**
     * 获取用户权限缓存
     *
     * @param userId   用户ID
     * @param tenantId 租户ID
     * @return 权限列表（不存在返回 Optional.empty()）
     */
    Optional<List<String>> getPermissions(Long userId, Long tenantId);

    /**
     * 清除指定用户的权限缓存
     *
     * @param userId 用户ID
     */
    void clearUserPermissions(Long userId);

    /**
     * 缓存空值（防止缓存穿透）
     *
     * @param userId        用户ID
     * @param tenantId      租户ID
     * @param expireMinutes 过期时间（分钟）
     */
    void cacheNullValue(Long userId, Long tenantId, long expireMinutes);
}
