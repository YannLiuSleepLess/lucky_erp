package com.erp.auth.domain.entity.valueobject;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;

@Getter
@AllArgsConstructor
@EqualsAndHashCode
public final class TenantInfo {
    private final String tenantCustomId; // 租户自定义ID
    private final String tenantName; // 租户名称
    private final String tenantCode; // 租户代码
    private final String contact; // 联系人
    private final String contactPhone; // 联系电话
}