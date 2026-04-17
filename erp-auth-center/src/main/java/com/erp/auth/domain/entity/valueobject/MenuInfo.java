package com.erp.auth.domain.entity.valueobject;

import lombok.Getter;

@Getter
public final class MenuInfo {
    private final String menuName;
    private final Integer menuType;
    private final String permissionFlag;
    private final String path;
    private final String icon;
    private final Integer sort;
    private final Long parentId;

    public MenuInfo(String menuName, Integer menuType, String permissionFlag, String path, String icon, Integer sort, Long parentId) {
        this.menuName = menuName;
        this.menuType = menuType;
        this.permissionFlag = permissionFlag;
        this.path = path;
        this.icon = icon;
        this.sort = sort;
        this.parentId = parentId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MenuInfo menuInfo = (MenuInfo) o;
        return menuName.equals(menuInfo.menuName) && menuType.equals(menuInfo.menuType) && permissionFlag.equals(menuInfo.permissionFlag) && path.equals(menuInfo.path) && icon.equals(menuInfo.icon) && sort.equals(menuInfo.sort) && parentId.equals(menuInfo.parentId);
    }

    @Override
    public int hashCode() {
        int result = menuName.hashCode();
        result = 31 * result + menuType.hashCode();
        result = 31 * result + permissionFlag.hashCode();
        result = 31 * result + path.hashCode();
        result = 31 * result + icon.hashCode();
        result = 31 * result + sort.hashCode();
        result = 31 * result + parentId.hashCode();
        return result;
    }
}