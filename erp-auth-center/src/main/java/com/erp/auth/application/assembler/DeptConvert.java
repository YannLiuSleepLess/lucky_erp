package com.erp.auth.application.assembler;

import com.erp.auth.application.dto.DeptDTO;
import com.erp.auth.domain.entity.Dept;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface DeptConvert {
    DeptConvert INSTANCE = Mappers.getMapper(DeptConvert.class);

    @Mapping(source = "deptName", target = "deptInfo.deptName")
    @Mapping(source = "manager", target = "deptInfo.manager")
    @Mapping(source = "contact", target = "deptInfo.contact")
    @Mapping(source = "parentId", target = "deptInfo.parentId")
    Dept deptDTOToEntityConvert(DeptDTO deptDTO);

    @Mapping(source = "deptInfo.deptName", target = "deptName")
    @Mapping(source = "deptInfo.manager", target = "manager")
    @Mapping(source = "deptInfo.contact", target = "contact")
    @Mapping(source = "deptInfo.parentId", target = "parentId")
    @Mapping(source = "createTime", target = "createTime")
    DeptDTO deptToDTO(Dept dept);
}
