package com.erp.auth.domain.entity.valueobject;

import lombok.Value;

@Value
public class MenuInfo {
    String menuName;
    Integer menuType;
    String permissionFlag;
    String path;
    String icon;
    Integer sort;
    Long parentId;
}