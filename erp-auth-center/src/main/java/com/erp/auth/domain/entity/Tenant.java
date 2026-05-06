package com.erp.auth.domain.entity;

import com.erp.auth.domain.entity.valueobject.TenantInfo;
import com.erp.auth.exception.AuthErrorCodeEnum;
import com.erp.common.constant.CommonStatusConstant;
import com.erp.common.exception.BusinessException;
import lombok.Getter;

import java.io.Serializable;

/**
 * 租户聚合根
 * 聚合根，代表系统中的多租户对象，负责管理租户相关的业务规则和不变性约束
 *
 * @author ERP Team
 */
@Getter
public class Tenant implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 租户ID
     */
    private Long id;

    /**
     * 所属租户ID（用于多租户隔离）
     */
    private Long tenantId;

    /**
     * 租户信息，包含租户名称、代码、联系人等
     */
    private TenantInfo tenantInfo;

    /**
     * 租户状态：1-启用，2-禁用
     */
    private Integer status;

    protected Tenant() {
    }

    public Tenant(Long id, Long tenantId, TenantInfo tenantInfo, Integer status) {
        this.id = id;
        this.tenantId = tenantId;
        this.tenantInfo = tenantInfo;
        this.status = status != null ? status : CommonStatusConstant.STATUS_ENABLED;
    }

    /**
     * 启用租户
     */
    public void enable() {
        if (this.status != null && this.status == CommonStatusConstant.STATUS_ENABLED) {
            throw new BusinessException(AuthErrorCodeEnum.TENANT_ALREADY_ENABLED);
        }
        this.status = CommonStatusConstant.STATUS_ENABLED;
    }

    /**
     * 禁用租户
     */
    public void disable() {
        if (this.status != null && this.status == CommonStatusConstant.STATUS_DISABLED) {
            throw new BusinessException(AuthErrorCodeEnum.TENANT_ALREADY_DISABLED);
        }
        this.status = CommonStatusConstant.STATUS_DISABLED;
    }

    /**
     * 更新租户信息
     *
     * @param newInfo 新的租户信息
     */
    public void updateInfo(TenantInfo newInfo) {
        if (newInfo == null) {
            throw new BusinessException(AuthErrorCodeEnum.TENANT_INFO_REQUIRED);
        }
        this.tenantInfo = newInfo;
    }

    /**
     * 检查租户是否有效(已启用)
     *
     * @return true-有效, false-无效
     */
    public boolean isValid() {
        return this.status != null && this.status == CommonStatusConstant.STATUS_ENABLED;
    }

    // 关联关系：一个Tenant关联多个User（一对多）
    // 注意：这里只定义关联关系，实际实现通过仓储层处理
}
