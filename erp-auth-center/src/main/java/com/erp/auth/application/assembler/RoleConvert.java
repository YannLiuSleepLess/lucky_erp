package com.erp.auth.application.assembler;

import com.erp.auth.application.dto.RoleDTO;
import com.erp.auth.domain.entity.Role;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

/**
 * 角色对象转换器
 * 负责Role实体与RoleDTO之间的相互转换
 *
 * @author ERP Team
 */
@Mapper(componentModel = "spring")
public interface RoleConvert {
    /**
     * 获取转换器实例
     */
    RoleConvert INSTANCE = Mappers.getMapper(RoleConvert.class);

    /**
     * 将RoleDTO转换为Role实体
     *
     * @param roleDTO 角色数据传输对象
     * @return 角色实体
     */
    @Mapping(source = "roleCode", target = "roleInfo.roleCode")
    @Mapping(source = "roleName", target = "roleInfo.roleName")
    @Mapping(source = "roleDesc", target = "roleInfo.roleDesc")
    @Mapping(source = "permissionFlag", target = "roleInfo.permissionFlag")
    @Mapping(source = "status", target = "status")
    @Mapping(source = "createTime", target = "createTime")
    Role roleDTOToEntityConvert(RoleDTO roleDTO);

    /**
     * 将Role实体转换为RoleDTO
     *
     * @param role 角色实体
     * @return 角色数据传输对象
     */
    @Mapping(source = "roleInfo.roleCode", target = "roleCode")
    @Mapping(source = "roleInfo.roleName", target = "roleName")
    @Mapping(source = "roleInfo.roleDesc", target = "roleDesc")
    @Mapping(source = "roleInfo.permissionFlag", target = "permissionFlag")
    @Mapping(source = "status", target = "status")
    @Mapping(source = "createTime", target = "createTime")
    RoleDTO roleToDTO(Role role);
}
