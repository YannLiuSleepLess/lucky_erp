package com.erp.common.handler;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.erp.common.tenant.TenantContextHolder;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * MyBatis Plus自动填充处理器
 * 在插入和更新操作时自动填充审计字段
 * <p>
 * 主要功能：
 * - 插入时自动填充创建时间、更新时间、租户ID、创建人ID
 * - 更新时自动填充更新时间、更新人ID
 *
 * @author ERP Team
 */
@Slf4j
@Component
public class AutoFillMetaObjectHandler implements MetaObjectHandler {

    /**
     * 插入时自动填充
     * 填充字段：createTime、updateTime、tenantId、createdBy、updatedBy、deleted
     *
     * @param metaObject MyBatis Plus元数据对象
     */
    @Override
    public void insertFill(MetaObject metaObject) {
        log.info("=== 开始自动填充 ===");
        log.info("MetaObject原始对象类型: {}", metaObject.getOriginalObject().getClass().getName());

        LocalDateTime now = LocalDateTime.now();
        this.strictInsertFill(metaObject, "createTime", LocalDateTime.class, now);
        this.strictInsertFill(metaObject, "updateTime", LocalDateTime.class, now);

        // 检查tenantId字段当前值（优先使用业务代码设置的值）
        Object currentTenantId = this.getFieldValByName("tenantId", metaObject);
        log.info("tenantId字段当前值: {}", currentTenantId);

        // 如果业务代码已经设置了tenantId，则不覆盖（支持跨租户创建场景）
        if (currentTenantId != null) {
            log.info("业务代码已设置tenantId: {}，保持原值", currentTenantId);
        } else {
            // 如果未设置，从上下文获取租户ID
            Long contextTenantId = TenantContextHolder.getTenantId();
            log.info("从上下文获取的租户ID: {}", contextTenantId);

            // 如果上下文也为空，设置为默认值0（表示系统级数据）
            if (contextTenantId == null) {
                contextTenantId = 0L;
                log.debug("租户ID为空，使用默认值: {}", contextTenantId);
            }

            // 填充租户ID
            this.setFieldValByName("tenantId", contextTenantId, metaObject);
            log.info("自动填充tenantId: {}", contextTenantId);
        }

        // 自动填充创建人和更新人ID
        Long userId = getCurrentUserId();
        this.strictInsertFill(metaObject, "createdBy", Long.class, userId);
        this.strictInsertFill(metaObject, "updatedBy", Long.class, userId);

        // 自动填充逻辑删除标记，默认为0（未删除）
        this.strictInsertFill(metaObject, "deleted", Integer.class, 0);

        // 验证最终值
        Object finalTenantId = this.getFieldValByName("tenantId", metaObject);
        log.info("最终的tenantId值: {}", finalTenantId);
        log.info("=== 自动填充完成 ===");
    }

    /**
     * 更新时自动填充
     * 填充字段：updateTime、updatedBy
     *
     * @param metaObject MyBatis Plus元数据对象
     */
    @Override
    public void updateFill(MetaObject metaObject) {
        LocalDateTime now = LocalDateTime.now();
        this.strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, now);

        // 自动填充更新人ID
        Long userId = getCurrentUserId();
        this.strictUpdateFill(metaObject, "updatedBy", Long.class, userId);
    }

    /**
     * 获取当前用户ID
     * TODO: 根据实际项目的认证体系实现，目前返回默认值1L
     *
     * @return 当前用户ID
     */
    private Long getCurrentUserId() {
        // TODO: 从SecurityContext或JWT Token中获取当前用户ID
        // 示例：return SecurityContextHolder.getContext().getAuthentication().getPrincipal().getId();
        return 1L;
    }
}
