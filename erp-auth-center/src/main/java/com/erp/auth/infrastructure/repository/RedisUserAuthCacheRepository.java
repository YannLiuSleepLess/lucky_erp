package com.erp.auth.infrastructure.repository;

import com.erp.auth.domain.repository.UserAuthCacheRepository;
import com.erp.common.redis.RedisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * 基于 Redis 的用户权限缓存仓储实现
 *
 * @author ERP Team
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class RedisUserAuthCacheRepository implements UserAuthCacheRepository {

    /**
     * 用户权限缓存Key前缀
     */
    private static final String USER_PERMISSIONS_KEY_PREFIX = "auth:user:permissions:";

    private final RedisService redisService;

    @Override
    public void cachePermissions(Long userId, Long tenantId, List<String> permissions, long expireSeconds) {
        String key = buildPermissionsKey(userId, tenantId);
        // 将权限列表转换为逗号分隔的字符串存储
        String permissionsStr = String.join(",", permissions);
        redisService.set(key, permissionsStr, expireSeconds);
        log.debug("缓存用户权限: userId={}, tenantId={}, permissions={}", userId, tenantId, permissions);
    }

    @Override
    public Optional<List<String>> getPermissions(Long userId, Long tenantId) {
        String key = buildPermissionsKey(userId, tenantId);
        return redisService.get(key)
                .map(permissionsStr -> {
                    // 检查是否为空值标记
                    if ("NULL".equals(permissionsStr)) {
                        return List.of();
                    }
                    // 解析权限列表
                    return Arrays.asList(permissionsStr.split(","));
                });
    }

    @Override
    public void clearUserPermissions(Long userId) {
        // 使用模式匹配删除该用户的所有租户权限缓存
        String pattern = USER_PERMISSIONS_KEY_PREFIX + userId + ":*";
        Long deletedCount = redisService.deleteByPattern(pattern);
        log.info("清除用户权限缓存: userId={}, deletedCount={}", userId, deletedCount);
    }

    @Override
    public void cacheNullValue(Long userId, Long tenantId, long expireMinutes) {
        String key = buildPermissionsKey(userId, tenantId);
        // 缓存空值标记，防止缓存穿透
        redisService.set(key, "NULL", TimeUnit.MINUTES.toSeconds(expireMinutes));
        log.debug("缓存空值（防穿透）: userId={}, tenantId={}", userId, tenantId);
    }

    /**
     * 构建权限缓存Key
     *
     * @param userId   用户ID
     * @param tenantId 租户ID
     * @return Redis Key
     */
    private String buildPermissionsKey(Long userId, Long tenantId) {
        return USER_PERMISSIONS_KEY_PREFIX + userId + ":" + tenantId;
    }
}
