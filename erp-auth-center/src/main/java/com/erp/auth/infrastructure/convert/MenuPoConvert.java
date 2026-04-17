package com.erp.auth.infrastructure.convert;

import com.erp.auth.domain.entity.Menu;
import com.erp.auth.infrastructure.po.MenuPO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface MenuPoConvert {
    MenuPoConvert INSTANCE = Mappers.getMapper(MenuPoConvert.class);

    @Mapping(source = "menuName", target = "menuInfo.menuName")
    @Mapping(source = "menuType", target = "menuInfo.menuType")
    @Mapping(source = "permissionFlag", target = "menuInfo.permissionFlag")
    @Mapping(source = "path", target = "menuInfo.path")
    @Mapping(source = "icon", target = "menuInfo.icon")
    @Mapping(source = "sort", target = "menuInfo.sort")
    @Mapping(source = "parentId", target = "menuInfo.parentId")
    @Mapping(source = "tenantId", target = "tenantId")
    Menu menuPOToEntity(MenuPO menuPO);

    @Mapping(source = "menuInfo.menuName", target = "menuName")
    @Mapping(source = "menuInfo.menuType", target = "menuType")
    @Mapping(source = "menuInfo.permissionFlag", target = "permissionFlag")
    @Mapping(source = "menuInfo.path", target = "path")
    @Mapping(source = "menuInfo.icon", target = "icon")
    @Mapping(source = "menuInfo.sort", target = "sort")
    @Mapping(source = "menuInfo.parentId", target = "parentId")
    @Mapping(source = "tenantId", target = "tenantId")
    MenuPO menuToPO(Menu menu);
}
