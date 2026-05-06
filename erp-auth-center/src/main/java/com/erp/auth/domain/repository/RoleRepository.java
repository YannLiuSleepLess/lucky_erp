package com.erp.auth.domain.repository;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.auth.domain.dto.req.RolePageQueryReqDTO;
import com.erp.auth.domain.entity.Role;

import java.util.List;

/**
 * 角色仓储接口
 * 定义角色实体的数据访问方法
 *
 * @author ERP Team
 */
public interface RoleRepository {
    /**
     * 保存角色
     *
     * @param role 角色实体
     * @return 保存后的角色实体
     */
    Role save(Role role);

    /**
     * 根据ID删除角色
     *
     * @param id 角色ID
     */
    void deleteById(Long id);

    /**
     * 根据ID查询角色
     *
     * @param id 角色ID
     * @return 角色实体，不存在则返回null
     */
    Role findById(Long id);

    /**
     * 查询所有角色列表
     *
     * @return 角色实体列表
     */
    List<Role> findAll();

    /**
     * 根据菜单ID查询角色列表
     *
     * @param menuId 菜单ID
     * @return 角色实体列表
     */
    List<Role> findByMenuId(Long menuId);

    /**
     * 根据角色ID查询已绑定的菜单ID列表
     *
     * @param roleId 角色ID
     * @return 菜单ID列表
     */
    List<Long> findMenuIdsByRoleId(Long roleId);

    /**
     * 分页查询角色
     * 支持多条件组合查询（角色名称、角色编码、状态）
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 角色分页数据
     */
    IPage<Role> pageQuery(RolePageQueryReqDTO queryReqDTO);

    /**
     * 根据关键词模糊查询角色（支持角色名称和角色编码）
     *
     * @param keyword 查询关键词
     * @return 角色列表
     */
    List<Role> findByKeyword(String keyword);

    /**
     * 为角色分配菜单
     * 先删除原有关系，再批量插入新关系
     *
     * @param roleId  角色ID
     * @param menuIds 菜单ID列表
     */
    void assignMenus(Long roleId, List<Long> menuIds);
}