package com.erp.auth.infrastructure.convert;

import com.erp.auth.domain.entity.Role;
import com.erp.auth.infrastructure.po.RolePO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface RolePoConvert {
    RolePoConvert INSTANCE = Mappers.getMapper(RolePoConvert.class);

    @Mapping(source = "roleCode", target = "roleInfo.roleCode")
    @Mapping(source = "roleName", target = "roleInfo.roleName")
    @Mapping(source = "roleDesc", target = "roleInfo.roleDesc")
    @Mapping(source = "permissionFlag", target = "roleInfo.permissionFlag")
    @Mapping(source = "tenantId", target = "tenantId")
    @Mapping(source = "status", target = "status")
    @Mapping(source = "createTime", target = "createTime")
    Role rolePOToEntity(RolePO rolePO);

    @Mapping(source = "roleInfo.roleCode", target = "roleCode")
    @Mapping(source = "roleInfo.roleName", target = "roleName")
    @Mapping(source = "roleInfo.roleDesc", target = "roleDesc")
    @Mapping(source = "roleInfo.permissionFlag", target = "permissionFlag")
    @Mapping(source = "tenantId", target = "tenantId")
    @Mapping(source = "status", target = "status")
    @Mapping(source = "createTime", target = "createTime")
    RolePO roleToPO(Role role);

}
