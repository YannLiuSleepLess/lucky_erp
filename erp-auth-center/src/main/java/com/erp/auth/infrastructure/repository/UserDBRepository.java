package com.erp.auth.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.auth.domain.dto.req.UserPageQueryReqDTO;
import com.erp.auth.domain.entity.User;
import com.erp.auth.domain.repository.UserRepository;
import com.erp.auth.infrastructure.convert.UserPoConvert;
import com.erp.auth.infrastructure.mapper.UserMapper;
import com.erp.auth.infrastructure.mapper.UserRoleMapper;
import com.erp.auth.infrastructure.po.UserPO;
import com.erp.auth.infrastructure.po.UserRolePO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户仓储实现
 * <p>基于MyBatis-Plus实现用户数据的持久化操作</p>
 */
@Repository
@RequiredArgsConstructor
public class UserDBRepository implements UserRepository {

    private final UserMapper userMapper;
    private final UserRoleMapper userRoleMapper;

    @Override
    public User save(User user) {
        UserPO po = UserPoConvert.INSTANCE.userToPO(user);
        if (po.getId() == null) {
            userMapper.insert(po);
        } else {
            userMapper.updateById(po);
        }
        return UserPoConvert.INSTANCE.userPOToEntity(po);
    }

    @Override
    public void deleteById(Long id) {
        userMapper.deleteById(id);
    }

    @Override
    public void assignRole(Long userId, Long roleId) {
        if (userId == null || roleId == null) {
            return;
        }
        // 单角色模型：先删除旧关联，再插入新关联
        userMapper.deleteRolesByUserId(userId);

        // 创建用户角色关联对象，利用 MyBatis-Plus 自动填充功能
        UserRolePO userRole = new UserRolePO();
        userRole.setUserId(userId);
        userRole.setRoleId(roleId);
        // tenantId、createTime、createdBy、deleted 等字段由 MyBatis-Plus 自动填充
        userRoleMapper.insert(userRole);
    }

    @Override
    public User findById(Long id) {
        UserPO po = userMapper.selectById(id);
        return po != null ? UserPoConvert.INSTANCE.userPOToEntity(po) : null;
    }

    @Override
    public List<Long> findRoleIdsByUserId(Long userId) {
        return userMapper.selectRoleIdsByUserId(userId);
    }

    @Override
    public User findByAccount(String account) {
        LambdaQueryWrapper<UserPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserPO::getAccount, account);
        UserPO po = userMapper.selectOne(wrapper);
        return po != null ? UserPoConvert.INSTANCE.userPOToEntity(po) : null;
    }

    @Override
    public List<User> findByRoleId(Long roleId) {
        // 实际实现需要通过用户-角色关联表查询
        // 这里简化实现，实际项目中需要根据数据库设计实现
        LambdaQueryWrapper<UserPO> wrapper = new LambdaQueryWrapper<>();
        // 假设有user_role关联表，通过子查询或联表查询实现
        // 这里暂时返回空列表，实际项目中需要实现具体逻辑
        return userMapper.selectList(wrapper).stream()
                .map(UserPoConvert.INSTANCE::userPOToEntity)
                .collect(Collectors.toList());
    }

    @Override
    public List<User> findByTenantId(Long tenantId) {
        LambdaQueryWrapper<UserPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserPO::getTenantId, tenantId);
        List<UserPO> pos = userMapper.selectList(wrapper);
        return pos.stream().map(UserPoConvert.INSTANCE::userPOToEntity).collect(Collectors.toList());
    }

    @Override
    public List<User> findByDeptId(Long deptId) {
        LambdaQueryWrapper<UserPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserPO::getDeptId, deptId);
        List<UserPO> pos = userMapper.selectList(wrapper);
        return pos.stream().map(UserPoConvert.INSTANCE::userPOToEntity).collect(Collectors.toList());
    }

    @Override
    public IPage<User> pageQuery(UserPageQueryReqDTO queryReqDTO) {
        // 创建分页对象
        Page<UserPO> page = new Page<>(queryReqDTO.getPageNum(), queryReqDTO.getPageSize());

        // 构建查询条件
        LambdaQueryWrapper<UserPO> wrapper = new LambdaQueryWrapper<>();

        // 账号模糊查询
        if (StringUtils.hasText(queryReqDTO.getAccount())) {
            wrapper.like(UserPO::getAccount, queryReqDTO.getAccount());
        }

        // 姓名模糊查询
        if (StringUtils.hasText(queryReqDTO.getName())) {
            wrapper.like(UserPO::getName, queryReqDTO.getName());
        }

        // 手机号模糊查询
        if (StringUtils.hasText(queryReqDTO.getPhone())) {
            wrapper.like(UserPO::getPhone, queryReqDTO.getPhone());
        }

        // 状态精确匹配
        if (queryReqDTO.getStatus() != null) {
            wrapper.eq(UserPO::getStatus, queryReqDTO.getStatus());
        }

        // 租户ID精确匹配（由前端传入，支持跨租户查询）
        if (queryReqDTO.getTenantId() != null) {
            wrapper.eq(UserPO::getTenantId, queryReqDTO.getTenantId());
        }

        // 应用排序
        applySorting(wrapper, queryReqDTO.getOrderBy(), queryReqDTO.getOrderDirection());

        // 执行分页查询
        // 注意：auth_user 表已配置为忽略多租户，不会自动添加 tenant_id 条件
        IPage<UserPO> poPage = userMapper.selectPage(page, wrapper);

        // 转换为领域实体分页对象
        Page<User> userPage = new Page<>(poPage.getCurrent(), poPage.getSize(), poPage.getTotal());
        List<User> userList = poPage.getRecords().stream()
                .map(UserPoConvert.INSTANCE::userPOToEntity)
                .collect(Collectors.toList());
        userPage.setRecords(userList);

        return userPage;
    }

    /**
     * 应用排序条件
     *
     * @param wrapper        查询包装器
     * @param orderBy        排序字段
     * @param orderDirection 排序方向
     */
    private void applySorting(LambdaQueryWrapper<UserPO> wrapper, String orderBy, String orderDirection) {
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
                    wrapper.orderByAsc(UserPO::getCreateTime);
                } else {
                    wrapper.orderByDesc(UserPO::getCreateTime);
                }
                break;
            case "updateTime":
                if (isAsc) {
                    wrapper.orderByAsc(UserPO::getUpdateTime);
                } else {
                    wrapper.orderByDesc(UserPO::getUpdateTime);
                }
                break;
            case "name":
                if (isAsc) {
                    wrapper.orderByAsc(UserPO::getName);
                } else {
                    wrapper.orderByDesc(UserPO::getName);
                }
                break;
            case "account":
                if (isAsc) {
                    wrapper.orderByAsc(UserPO::getAccount);
                } else {
                    wrapper.orderByDesc(UserPO::getAccount);
                }
                break;
            default:
                // 未知字段，默认按创建时间倒序
                wrapper.orderByDesc(UserPO::getCreateTime);
                break;
        }
    }

    @Override
    public List<User> findByKeyword(String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return new ArrayList<>();
        }

        LambdaQueryWrapper<UserPO> wrapper = new LambdaQueryWrapper<>();
        // 支持用户名或账号模糊查询
        wrapper.and(w -> w.like(UserPO::getName, keyword)
                .or()
                .like(UserPO::getAccount, keyword));
        // 按创建时间倒序
        wrapper.orderByDesc(UserPO::getCreateTime);

        List<UserPO> poList = userMapper.selectList(wrapper);
        return poList.stream()
                .map(UserPoConvert.INSTANCE::userPOToEntity)
                .collect(Collectors.toList());
    }
}