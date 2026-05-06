package com.erp.auth.domain.entity.valueobject;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 租户和用户联合验证结果
 * 用于单次查询完成多重验证：租户是否存在、租户是否启用、用户是否存在、用户是否属于该租户
 *
 * @author ERP Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TenantUserValidationResult {

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户账号
     */
    private String account;

    /**
     * 用户姓名
     */
    private String name;

    /**
     * 用户状态（1-启用，0-禁用）
     */
    private Integer userStatus;

    /**
     * 租户ID
     */
    private Long tenantId;

    /**
     * 租户状态（1-启用，0-禁用）
     */
    private Integer tenantStatus;

    /**
     * 用户权限标识列表（逗号分隔）
     */
    private String permissionFlags;

    /**
     * 验证是否通过
     *
     * @return true-验证通过，false-验证失败
     */
    public boolean isValid() {
        return userId != null && tenantId != null
                && userStatus != null && userStatus == 1
                && tenantStatus != null && tenantStatus == 1;
    }

    /**
     * 获取失败原因
     *
     * @return 失败原因描述
     */
    public String getFailureReason() {
        if (userId == null || tenantId == null) {
            return "用户不存在或不属于该租户";
        }
        if (tenantStatus != null && tenantStatus != 1) {
            return "租户已被禁用";
        }
        if (userStatus != null && userStatus != 1) {
            return "用户已被禁用";
        }
        return "未知错误";
    }
}
