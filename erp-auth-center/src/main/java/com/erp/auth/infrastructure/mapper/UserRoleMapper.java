package com.erp.auth.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.erp.auth.infrastructure.po.UserRolePO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户-角色关联表 Mapper
 */
@Mapper
public interface UserRoleMapper extends BaseMapper<UserRolePO> {
}
