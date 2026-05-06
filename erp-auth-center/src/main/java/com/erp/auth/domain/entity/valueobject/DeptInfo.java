package com.erp.auth.domain.entity.valueobject;

import lombok.Value;

@Value
public class DeptInfo {
    String deptName;
    String manager;
    String contact;
    Long parentId;
}