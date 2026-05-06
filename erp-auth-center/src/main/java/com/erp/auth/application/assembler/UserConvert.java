package com.erp.auth.application.assembler;

import com.erp.auth.domain.dto.UserDTO;
import com.erp.auth.domain.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

/**
 * 用户对象转换器
 * 负责User实体与UserDTO之间的相互转换
 *
 * @author ERP Team
 */
@Mapper(componentModel = "spring")
public interface UserConvert {
    /**
     * 获取转换器实例
     */
    UserConvert INSTANCE = Mappers.getMapper(UserConvert.class);

    /**
     * 将UserDTO转换为User实体
     *
     * @param userDTO 用户数据传输对象
     * @return 用户实体
     */
    @Mapping(source = "account", target = "loginInfo.account")
    @Mapping(source = "password", target = "loginInfo.password")
    @Mapping(source = "loginStatus", target = "loginInfo.loginStatus")
    @Mapping(source = "name", target = "userInfo.name")
    @Mapping(source = "phone", target = "userInfo.phone")
    @Mapping(source = "email", target = "userInfo.email")
    @Mapping(source = "gender", target = "userInfo.gender")
    @Mapping(source = "status", target = "status")
    @Mapping(source = "deptId", target = "deptId")
    @Mapping(source = "tenantId", target = "tenantId")
    @Mapping(source = "roleId", target = "roleId")
    User userDTOToEntityConvert(UserDTO userDTO);

    /**
     * 将User实体转换为UserDTO
     *
     * @param user 用户实体
     * @return 用户数据传输对象
     */
    @Mapping(source = "loginInfo.account", target = "account")
    @Mapping(source = "loginInfo.password", target = "password")
    @Mapping(source = "loginInfo.loginStatus", target = "loginStatus")
    @Mapping(source = "userInfo.name", target = "name")
    @Mapping(source = "userInfo.phone", target = "phone")
    @Mapping(source = "userInfo.email", target = "email")
    @Mapping(source = "userInfo.gender", target = "gender")
    @Mapping(source = "status", target = "status")
    @Mapping(source = "deptId", target = "deptId")
    @Mapping(source = "tenantId", target = "tenantId")
    @Mapping(source = "createTime", target = "createTime")
    @Mapping(source = "roleId", target = "roleId")
    UserDTO userToDTO(User user);
}
