package com.erp.auth.domain.repository;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.auth.domain.dto.req.UserPageQueryReqDTO;
import com.erp.auth.domain.entity.User;

import java.util.List;

/**
 * 用户仓储接口
 * 定义用户实体的数据访问方法
 *
 * @author ERP Team
 */
public interface UserRepository {
    /**
     * 保存用户
     *
     * @param user 用户实体
     * @return 保存后的用户实体
     */
    User save(User user);

    /**
     * 分配用户角色（单角色模型）
     *
     * @param userId 用户ID
     * @param roleId 角色ID
     */
    void assignRole(Long userId, Long roleId);

    /**
     * 根据ID删除用户
     *
     * @param id 用户ID
     */
    void deleteById(Long id);

    /**
     * 根据ID查询用户
     *
     * @param id 用户ID
     * @return 用户实体，不存在则返回null
     */
    User findById(Long id);

    /**
     * 查询用户的角色ID列表
     *
     * @param userId 用户ID
     * @return 角色ID列表
     */
    List<Long> findRoleIdsByUserId(Long userId);

    /**
     * 根据账号查询用户
     *
     * @param account 账号
     * @return 用户实体，不存在则返回null
     */
    User findByAccount(String account);

    /**
     * 根据角色ID查询用户列表
     *
     * @param roleId 角色ID
     * @return 用户实体列表
     */
    List<User> findByRoleId(Long roleId);

    /**
     * 根据租户ID查询用户列表
     *
     * @param tenantId 租户ID
     * @return 用户实体列表
     */
    List<User> findByTenantId(Long tenantId);

    /**
     * 根据部门ID查询用户列表
     *
     * @param deptId 部门ID
     * @return 用户实体列表
     */
    List<User> findByDeptId(Long deptId);

    /**
     * 分页查询用户
     * 支持多条件组合查询，不受多租户限制，可查询所有租户下的用户数据
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 用户分页数据
     */
    IPage<User> pageQuery(UserPageQueryReqDTO queryReqDTO);

    /**
     * 根据关键词模糊查询用户（支持用户名和账号）
     *
     * @param keyword 查询关键词
     * @return 用户列表
     */
    List<User> findByKeyword(String keyword);
}