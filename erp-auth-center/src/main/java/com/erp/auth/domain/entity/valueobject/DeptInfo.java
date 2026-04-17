package com.erp.auth.domain.entity.valueobject;

import lombok.Getter;

@Getter
public final class DeptInfo {
    private final String deptName;
    private final String manager;
    private final String contact;
    private final Long parentId;

    public DeptInfo(String deptName, String manager, String contact, Long parentId) {
        this.deptName = deptName;
        this.manager = manager;
        this.contact = contact;
        this.parentId = parentId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DeptInfo deptInfo = (DeptInfo) o;
        return deptName.equals(deptInfo.deptName) && manager.equals(deptInfo.manager) && contact.equals(deptInfo.contact) && parentId.equals(deptInfo.parentId);
    }

    @Override
    public int hashCode() {
        int result = deptName.hashCode();
        result = 31 * result + manager.hashCode();
        result = 31 * result + contact.hashCode();
        result = 31 * result + parentId.hashCode();
        return result;
    }
}