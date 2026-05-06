package com.erp.common.tenant;

import com.alibaba.ttl.TransmittableThreadLocal;
import lombok.extern.slf4j.Slf4j;

/**
 * 租户上下文持有者
 * 使用 TransmittableThreadLocal 确保在线程池等异步场景下也能正确传递租户ID
 * <p>
 * 注意：必须在所有场景下确保清理，避免内存泄漏和数据污染
 */
@Slf4j
public class TenantContextHolder {

    private static final TransmittableThreadLocal<Long> TENANT_ID_HOLDER = new TransmittableThreadLocal<>();
    private static final TransmittableThreadLocal<String> TENANT_CUSTOM_ID_HOLDER = new TransmittableThreadLocal<>();
    private static final String TENANT_ID_KEY = "tenantId";

    private TenantContextHolder() {
    }

    /**
     * 获取租户ID
     * 优先从本地线程获取，其次从 SEATA 上下文获取
     *
     * @return 租户ID（数据库主键）
     */
    public static Long getTenantId() {
        // 1. 优先从本地线程获取
        Long tenantId = TENANT_ID_HOLDER.get();
        if (tenantId != null) {
            return tenantId;
        }

        // 2. 从 SEATA 上下文获取
        tenantId = getSeataTenantId();
        if (tenantId != null) {
            return tenantId;
        }

        return null;
    }

    /**
     * 设置租户ID
     *
     * @param tenantId 租户ID（数据库主键）
     */
    public static void setTenantId(Long tenantId) {
        TENANT_ID_HOLDER.set(tenantId);
        // 同时设置到 SEATA 上下文（如果存在）
        setSeataTenantId(tenantId);
        log.debug("设置租户ID: {}", tenantId);
    }

    /**
     * 获取租户自定义ID
     *
     * @return 租户自定义ID
     */
    public static String getTenantCustomId() {
        return TENANT_CUSTOM_ID_HOLDER.get();
    }

    /**
     * 设置租户自定义ID
     *
     * @param tenantCustomId 租户自定义ID
     */
    public static void setTenantCustomId(String tenantCustomId) {
        TENANT_CUSTOM_ID_HOLDER.set(tenantCustomId);
        log.debug("设置租户自定义ID: {}", tenantCustomId);
    }

    /**
     * 清理租户ID
     * 必须在使用完毕后调用，防止内存泄漏和线程复用导致的数据污染
     */
    public static void clear() {
        Long tenantId = TENANT_ID_HOLDER.get();
        String tenantCustomId = TENANT_CUSTOM_ID_HOLDER.get();
        TENANT_ID_HOLDER.remove();
        TENANT_CUSTOM_ID_HOLDER.remove();
        // 同时清理 SEATA 上下文
        clearSeataTenantId();
        log.debug("清理租户上下文 - tenantId: {}, tenantCustomId: {}", tenantId, tenantCustomId);
    }

    /**
     * 安全地执行带租户上下文的任务
     * 确保任务执行后一定会清理上下文，即使发生异常
     *
     * @param tenantId 租户ID（数据库主键）
     * @param runnable 要执行的任务
     */
    public static void runWithTenant(Long tenantId, Runnable runnable) {
        try {
            setTenantId(tenantId);
            runnable.run();
        } finally {
            clear();
        }
    }

    /**
     * 安全地执行带租户上下文的任务（使用自定义ID）
     * 确保任务执行后一定会清理上下文，即使发生异常
     *
     * @param tenantCustomId 租户自定义ID
     * @param runnable       要执行的任务
     */
    public static void runWithTenantCustomId(String tenantCustomId, Runnable runnable) {
        try {
            setTenantCustomId(tenantCustomId);
            runnable.run();
        } finally {
            clear();
        }
    }

    /**
     * 安全地执行带租户上下文的有返回值任务
     * 确保任务执行后一定会清理上下文，即使发生异常
     *
     * @param tenantId 租户ID（数据库主键）
     * @param callable 要执行的任务
     * @param <T>      返回值类型
     * @return 任务执行结果
     */
    public static <T> T callWithTenant(Long tenantId, java.util.concurrent.Callable<T> callable) throws Exception {
        try {
            setTenantId(tenantId);
            return callable.call();
        } finally {
            clear();
        }
    }

    /**
     * 安全地执行带租户上下文的有返回值任务（使用自定义ID）
     * 确保任务执行后一定会清理上下文，即使发生异常
     *
     * @param tenantCustomId 租户自定义ID
     * @param callable       要执行的任务
     * @param <T>            返回值类型
     * @return 任务执行结果
     */
    public static <T> T callWithTenantCustomId(String tenantCustomId, java.util.concurrent.Callable<T> callable) throws Exception {
        try {
            setTenantCustomId(tenantCustomId);
            return callable.call();
        } finally {
            clear();
        }
    }

    private static Long getSeataTenantId() {
        try {
            // 尝试从 SEATA 上下文获取
            Class<?> rootContextClass = Class.forName("io.seata.core.context.RootContext");
            java.lang.reflect.Method getMethod = rootContextClass.getMethod("get", String.class);
            Object result = getMethod.invoke(null, TENANT_ID_KEY);
            if (result != null) {
                return Long.parseLong(String.valueOf(result));
            }
        } catch (ClassNotFoundException | NoSuchMethodException e) {
            // SEATA 不存在时忽略
            log.trace("SEATA not available, skip getting tenant context");
        } catch (ReflectiveOperationException | NumberFormatException e) {
            log.debug("Failed to get SEATA tenant context", e);
        }
        return null;
    }

    private static void setSeataTenantId(Long tenantId) {
        try {
            // 尝试设置到 SEATA 上下文
            Class<?> rootContextClass = Class.forName("io.seata.core.context.RootContext");
            java.lang.reflect.Method putMethod = rootContextClass.getMethod("put", String.class, String.class);
            if (tenantId != null) {
                putMethod.invoke(null, TENANT_ID_KEY, String.valueOf(tenantId));
            }
        } catch (ClassNotFoundException | NoSuchMethodException e) {
            // SEATA 不存在时忽略
            log.trace("SEATA not available, skip setting tenant context");
        } catch (ReflectiveOperationException e) {
            log.debug("Failed to set SEATA tenant context", e);
        }
    }

    private static void clearSeataTenantId() {
        try {
            // 尝试清理 SEATA 上下文
            Class<?> rootContextClass = Class.forName("io.seata.core.context.RootContext");
            java.lang.reflect.Method removeMethod = rootContextClass.getMethod("remove", String.class);
            removeMethod.invoke(null, TENANT_ID_KEY);
        } catch (ClassNotFoundException | NoSuchMethodException e) {
            // SEATA 不存在时忽略
            log.trace("SEATA not available, skip clearing tenant context");
        } catch (ReflectiveOperationException e) {
            log.debug("Failed to clear SEATA tenant context", e);
        }
    }
}
