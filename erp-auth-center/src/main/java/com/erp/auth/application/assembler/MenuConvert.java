package com.erp.auth.application.assembler;

import com.erp.auth.application.dto.MenuDTO;
import com.erp.auth.domain.entity.Menu;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface MenuConvert {
    MenuConvert INSTANCE = Mappers.getMapper(MenuConvert.class);

    @Mapping(source = "menuName", target = "menuInfo.menuName")
    @Mapping(source = "menuType", target = "menuInfo.menuType")
    @Mapping(source = "permissionFlag", target = "menuInfo.permissionFlag")
    @Mapping(source = "path", target = "menuInfo.path")
    @Mapping(source = "icon", target = "menuInfo.icon")
    @Mapping(source = "sort", target = "menuInfo.sort")
    @Mapping(source = "parentId", target = "menuInfo.parentId")
    Menu menuDTOToEntityConvert(MenuDTO menuDTO);

    @Mapping(source = "menuInfo.menuName", target = "menuName")
    @Mapping(source = "menuInfo.menuType", target = "menuType")
    @Mapping(source = "menuInfo.permissionFlag", target = "permissionFlag")
    @Mapping(source = "menuInfo.path", target = "path")
    @Mapping(source = "menuInfo.icon", target = "icon")
    @Mapping(source = "menuInfo.sort", target = "sort")
    @Mapping(source = "menuInfo.parentId", target = "parentId")
    MenuDTO menuToDTO(Menu menu);
}
