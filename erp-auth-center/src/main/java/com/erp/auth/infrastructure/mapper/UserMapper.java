package com.erp.auth.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.erp.auth.infrastructure.po.UserPO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UserMapper extends BaseMapper<UserPO> {

    /**
     * 为用户分配角色（单角色模型，先删后增）
     */
    @Delete("DELETE FROM user_role WHERE user_id = #{userId}")
    void deleteRolesByUserId(@Param("userId") Long userId);

    @Select("SELECT role_id FROM user_role WHERE user_id = #{userId}")
    List<Long> selectRoleIdsByUserId(@Param("userId") Long userId);
}