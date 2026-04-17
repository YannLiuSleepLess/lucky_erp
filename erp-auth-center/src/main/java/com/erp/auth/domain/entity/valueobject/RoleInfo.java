package com.erp.auth.domain.entity.valueobject;

import lombok.Getter;

@Getter
public final class RoleInfo {
    private final String roleCode;
    private final String roleName;
    private final String roleDesc;
    private final String permissionFlag;

    public RoleInfo(String roleCode, String roleName, String roleDesc, String permissionFlag) {
        this.roleCode = roleCode;
        this.roleName = roleName;
        this.roleDesc = roleDesc;
        this.permissionFlag = permissionFlag;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RoleInfo roleInfo = (RoleInfo) o;
        return roleCode.equals(roleInfo.roleCode) && roleName.equals(roleInfo.roleName) && roleDesc.equals(roleInfo.roleDesc) && permissionFlag.equals(roleInfo.permissionFlag);
    }

    @Override
    public int hashCode() {
        int result = roleCode.hashCode();
        result = 31 * result + roleName.hashCode();
        result = 31 * result + roleDesc.hashCode();
        result = 31 * result + permissionFlag.hashCode();
        return result;
    }
}