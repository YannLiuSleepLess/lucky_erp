package com.erp.auth.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.auth.domain.dto.req.RolePageQueryReqDTO;
import com.erp.auth.domain.entity.Role;
import com.erp.auth.domain.repository.RoleRepository;
import com.erp.auth.infrastructure.convert.RolePoConvert;
import com.erp.auth.infrastructure.mapper.RoleMapper;
import com.erp.auth.infrastructure.mapper.RoleMenuMapper;
import com.erp.auth.infrastructure.po.RoleMenuPO;
import com.erp.auth.infrastructure.po.RolePO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 角色仓储实现
 * <p>基于MyBatis-Plus实现角色数据的持久化操作</p>
 *
 * @author ERP Team
 */
@Repository
@RequiredArgsConstructor
public class RoleDBRepository implements RoleRepository {

    private final RoleMapper roleMapper;
    private final RoleMenuMapper roleMenuMapper;

    @Override
    public Role save(Role role) {
        RolePO po = RolePoConvert.INSTANCE.roleToPO(role);
        if (po.getId() == null) {
            roleMapper.insert(po);
        } else {
            roleMapper.updateById(po);
        }
        return RolePoConvert.INSTANCE.rolePOToEntity(po);
    }

    @Override
    public void deleteById(Long id) {
        roleMapper.deleteById(id);
    }

    @Override
    public Role findById(Long id) {
        RolePO po = roleMapper.selectById(id);
        return po != null ? RolePoConvert.INSTANCE.rolePOToEntity(po) : null;
    }

    @Override
    public List<Role> findAll() {
        List<RolePO> pos = roleMapper.selectList(null);
        return pos.stream().map(RolePoConvert.INSTANCE::rolePOToEntity).collect(Collectors.toList());
    }

    @Override
    public List<Role> findByMenuId(Long menuId) {
        // 这里需要实现根据menuId查询角色的逻辑
        // 由于角色和菜单是多对多关系，需要通过中间表查询
        List<RolePO> pos = roleMapper.selectRolesByMenuId(menuId);
        return pos.stream().map(RolePoConvert.INSTANCE::rolePOToEntity).collect(Collectors.toList());
    }

    @Override
    public List<Long> findMenuIdsByRoleId(Long roleId) {
        return roleMapper.selectMenuIdsByRoleId(roleId);
    }

    @Override
    public IPage<Role> pageQuery(RolePageQueryReqDTO queryReqDTO) {
        // 创建分页对象
        Page<RolePO> page = new Page<>(queryReqDTO.getPageNum(), queryReqDTO.getPageSize());

        // 构建查询条件
        LambdaQueryWrapper<RolePO> wrapper = new LambdaQueryWrapper<>();

        // 角色名称模糊查询
        if (StringUtils.hasText(queryReqDTO.getRoleName())) {
            wrapper.like(RolePO::getRoleName, queryReqDTO.getRoleName());
        }

        // 状态精确匹配
        if (queryReqDTO.getStatus() != null) {
            wrapper.eq(RolePO::getStatus, queryReqDTO.getStatus());
        }

        // 应用排序
        applySorting(wrapper, queryReqDTO.getOrderBy(), queryReqDTO.getOrderDirection());

        // 执行分页查询
        IPage<RolePO> poPage = roleMapper.selectPage(page, wrapper);

        // 转换为领域实体分页对象
        Page<Role> rolePage = new Page<>(poPage.getCurrent(), poPage.getSize(), poPage.getTotal());
        List<Role> roleList = poPage.getRecords().stream()
                .map(RolePoConvert.INSTANCE::rolePOToEntity)
                .collect(Collectors.toList());
        rolePage.setRecords(roleList);

        return rolePage;
    }

    /**
     * 应用排序条件
     *
     * @param wrapper        查询包装器
     * @param orderBy        排序字段
     * @param orderDirection 排序方向
     */
    private void applySorting(LambdaQueryWrapper<RolePO> wrapper, String orderBy, String orderDirection) {
        // 默认按创建时间倒序
        if (!StringUtils.hasText(orderBy)) {
            orderBy = "createTime";
        }
        if (!StringUtils.hasText(orderDirection)) {
            orderDirection = "DESC";
        }

        // 根据排序字段应用排序
        boolean isAsc = "ASC".equalsIgnoreCase(orderDirection);
        switch (orderBy) {
            case "createTime":
                if (isAsc) {
                    wrapper.orderByAsc(RolePO::getCreateTime);
                } else {
                    wrapper.orderByDesc(RolePO::getCreateTime);
                }
                break;
            case "updateTime":
                if (isAsc) {
                    wrapper.orderByAsc(RolePO::getUpdateTime);
                } else {
                    wrapper.orderByDesc(RolePO::getUpdateTime);
                }
                break;
            case "roleName":
                if (isAsc) {
                    wrapper.orderByAsc(RolePO::getRoleName);
                } else {
                    wrapper.orderByDesc(RolePO::getRoleName);
                }
                break;
            default:
                // 未知字段，默认按创建时间倒序
                wrapper.orderByDesc(RolePO::getCreateTime);
                break;
        }
    }

    @Override
    public void assignMenus(Long roleId, List<Long> menuIds) {
        // 1. 删除原有的角色菜单关联关系
        roleMenuMapper.deleteByRoleId(roleId);

        // 2. 批量插入新的关联关系
        if (menuIds != null && !menuIds.isEmpty()) {
            for (Long menuId : menuIds) {
                RoleMenuPO roleMenu = new RoleMenuPO();
                roleMenu.setRoleId(roleId);
                roleMenu.setMenuId(menuId);
                // 审计字段（createTime、updateTime、createdBy、updatedBy、deleted）由 MyBatis-Plus 自动填充
                roleMenuMapper.insert(roleMenu);
            }
        }
    }

    @Override
    public List<Role> findByKeyword(String keyword) {
        LambdaQueryWrapper<RolePO> wrapper = new LambdaQueryWrapper<>();

        // 如果有关键词，进行模糊查询（角色名称或角色编码）
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(RolePO::getRoleName, keyword)
                    .or()
                    .like(RolePO::getRoleCode, keyword));
        }

        // 按创建时间倒序
        wrapper.orderByDesc(RolePO::getCreateTime);

        // 限制返回20条
        wrapper.last("LIMIT 20");

        List<RolePO> poList = roleMapper.selectList(wrapper);
        return poList.stream()
                .map(RolePoConvert.INSTANCE::rolePOToEntity)
                .collect(Collectors.toList());
    }
}