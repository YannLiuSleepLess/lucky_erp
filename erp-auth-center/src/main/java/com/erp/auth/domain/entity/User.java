package com.erp.auth.domain.entity;

import com.erp.auth.domain.entity.valueobject.LoginInfo;
import com.erp.auth.domain.entity.valueobject.UserInfo;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户实体
 * 聚合根，代表系统中的用户对象
 *
 * @author ERP Team
 */
@Data
public class User {
    /**
     * 用户ID
     */
    private Long id;

    /**
     * 登录信息，包含用户名、密码等
     */
    private LoginInfo loginInfo;

    /**
     * 用户基本信息，包含姓名、电话、邮箱等
     */
    private UserInfo userInfo;

    /**
     * 所属部门ID
     */
    private Long deptId;

    /**
     * 所属租户ID
     */
    private Long tenantId;

    /**
     * 用户状态：0-禁用，1-启用
     */
    private Integer status;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 所属角色ID（单角色模型）
     */
    private Long roleId;

    // 关联关系：一个User关联多个Role（多对多，通过中间表关联）
    // 注：在领域模型中，聚合根负责管理关联关系，但为了保持聚合的边界清晰，
    // 这里不直接维护Role集合，而是通过应用服务或领域服务来处理关联关系
}
