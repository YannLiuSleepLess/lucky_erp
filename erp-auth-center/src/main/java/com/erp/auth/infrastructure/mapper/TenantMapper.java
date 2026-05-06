package com.erp.auth.infrastructure.mapper;

import com.baomidou.mybatisplus.annotation.InterceptorIgnore;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.erp.auth.domain.entity.valueobject.TenantUserValidationResult;
import com.erp.auth.infrastructure.po.TenantPO;
import org.apache.ibatis.annotations.*;

@Mapper
public interface TenantMapper extends BaseMapper<TenantPO> {

    @Select("SELECT * FROM tenant WHERE tenant_code = #{code}")
    TenantPO selectByCode(String code);

    @Select("SELECT * FROM tenant WHERE tenant_custom_id = #{tenantCustomId}")
    TenantPO selectByCustomId(String tenantCustomId);

    /**
     * 联合查询租户和用户信息
     * 用于身份验证，一次性完成多重校验：租户存在性、租户状态、用户存在性、用户归属
     * 注意：此方法在设置租户上下文之前调用，需要禁用租户拦截器
     *
     * @param userId   用户ID
     * @param tenantId 租户ID
     * @return 验证结果
     */
    @InterceptorIgnore(tenantLine = "true")  // 禁用租户拦截器，因为此时还未设置租户上下文
    @Select("""
            SELECT 
                u.id as user_id,
                u.account,
                u.name,
                u.status as user_status,
                t.id as tenant_id,
                t.status as tenant_status,
                string_agg(DISTINCT m.permission_flag, ',') as permission_flags
            FROM "user" u
            INNER JOIN tenant t ON u.tenant_id = t.id
            LEFT JOIN user_role ur ON u.id = ur.user_id
            LEFT JOIN role_menu rm ON ur.role_id = rm.role_id
            LEFT JOIN menu m ON rm.menu_id = m.id AND m.deleted = 0 AND m.permission_flag IS NOT NULL
            WHERE u.id = #{userId}
              AND t.id = #{tenantId}
              AND u.deleted = 0
              AND t.deleted = 0
            GROUP BY u.id, t.id
            """)
    @Results({
            @Result(property = "userId", column = "user_id"),
            @Result(property = "account", column = "account"),
            @Result(property = "name", column = "name"),
            @Result(property = "userStatus", column = "user_status"),
            @Result(property = "tenantId", column = "tenant_id"),
            @Result(property = "tenantStatus", column = "tenant_status"),
            @Result(property = "permissionFlags", column = "permission_flags")
    })
    TenantUserValidationResult selectTenantUserJoint(@Param("userId") Long userId,
                                                     @Param("tenantId") Long tenantId);
}
