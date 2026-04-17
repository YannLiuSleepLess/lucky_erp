package com.erp.auth.infrastructure.convert;

import com.erp.auth.domain.entity.Dept;
import com.erp.auth.infrastructure.po.DeptPO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface DeptPoConvert {
    DeptPoConvert INSTANCE = Mappers.getMapper(DeptPoConvert.class);

    @Mapping(source = "deptName", target = "deptInfo.deptName")
    @Mapping(source = "manager", target = "deptInfo.manager")
    @Mapping(source = "contact", target = "deptInfo.contact")
    @Mapping(source = "parentId", target = "deptInfo.parentId")
    @Mapping(source = "tenantId", target = "tenantId")
    Dept deptPOToEntity(DeptPO deptPO);

    @Mapping(source = "deptInfo.deptName", target = "deptName")
    @Mapping(source = "deptInfo.manager", target = "manager")
    @Mapping(source = "deptInfo.contact", target = "contact")
    @Mapping(source = "deptInfo.parentId", target = "parentId")
    @Mapping(source = "tenantId", target = "tenantId")
    DeptPO deptToPO(Dept dept);
}
