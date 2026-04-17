package com.erp.auth.infrastructure.convert;

import com.erp.auth.domain.entity.User;
import com.erp.auth.infrastructure.po.UserPO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface UserPoConvert {
    UserPoConvert INSTANCE = Mappers.getMapper(UserPoConvert.class);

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
    @Mapping(source = "createTime", target = "createTime")
    User userPOToEntity(UserPO userPO);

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
    UserPO userToPO(User user);
}
