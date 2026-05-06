package com.erp.auth.domain.entity.valueobject;

import lombok.Value;

@Value
public class RoleInfo {
    String roleCode;
    String roleName;
    String roleDesc;
}