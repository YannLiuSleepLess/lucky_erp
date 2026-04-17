package com.erp.auth.application.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.auth.application.assembler.RoleConvert;
import com.erp.auth.application.dto.RoleDTO;
import com.erp.auth.application.dto.req.RolePageQueryReqDTO;
import com.erp.auth.domain.entity.Role;
import com.erp.auth.domain.repository.RoleRepository;
import com.erp.common.exception.BusinessException;
import com.erp.common.result.PageResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 角色应用服务
 * 负责角色管理的业务流程编排
 *
 * @author ERP Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RoleAppService {

    private final RoleRepository roleRepository;
    private final StringRedisTemplate redisTemplate;

    /**
     * 保存角色信息
     *
     * @param dto 角色数据传输对象
     * @return 保存后的角色数据传输对象
     */
    public RoleDTO save(RoleDTO dto) {
        // 参数校验
        if (!StringUtils.hasText(dto.getRoleCode())) {
            throw new BusinessException(400, "角色编码不能为空");
        }
        if (!StringUtils.hasText(dto.getRoleName())) {
            throw new BusinessException(400, "角色名称不能为空");
        }

        Role role = RoleConvert.INSTANCE.roleDTOToEntityConvert(dto);
        role = roleRepository.save(role);
        return RoleConvert.INSTANCE.roleToDTO(role);
    }

    /**
     * 根据ID删除角色
     *
     * @param id 角色ID
     */
    public void deleteById(Long id) {
        roleRepository.deleteById(id);
    }

    /**
     * 根据ID查询角色信息
     *
     * @param id 角色ID
     * @return 角色数据传输对象，不存在则返回null
     */
    public RoleDTO findById(Long id) {
        Role role = roleRepository.findById(id);
        if (role == null) {
            return null;
        }

        RoleDTO dto = RoleConvert.INSTANCE.roleToDTO(role);

        // 查询并设置已绑定的菜单ID列表
        List<Long> menuIds = roleRepository.findMenuIdsByRoleId(id);
        dto.setMenuIds(menuIds);

        return dto;
    }

    /**
     * 查询所有角色列表
     *
     * @return 角色数据传输对象列表
     */
    public List<RoleDTO> findAll() {
        List<Role> roles = roleRepository.findAll();
        return roles.stream().map(RoleConvert.INSTANCE::roleToDTO).collect(Collectors.toList());
    }

    /**
     * 根据菜单ID查询角色列表
     *
     * @param menuId 菜单ID
     * @return 角色数据传输对象列表
     */
    public List<RoleDTO> findByMenuId(Long menuId) {
        List<Role> roles = roleRepository.findByMenuId(menuId);
        return roles.stream().map(RoleConvert.INSTANCE::roleToDTO).collect(Collectors.toList());
    }

    /**
     * 根据租户ID查询角色列表
     *
     * @param tenantId 租户ID
     * @return 角色数据传输对象列表
     */
    public List<RoleDTO> findByTenantId(Long tenantId) {
        List<Role> roles = roleRepository.findByTenantId(tenantId);
        return roles.stream().map(RoleConvert.INSTANCE::roleToDTO).collect(Collectors.toList());
    }

    /**
     * 为角色分配菜单权限
     *
     * @param roleId  角色ID
     * @param menuIds 菜单ID列表
     */
    public void assignMenus(Long roleId, List<Long> menuIds) {
        // 参数校验
        if (roleId == null) {
            throw new BusinessException(400, "角色ID不能为空");
        }

        // 验证角色是否存在
        Role role = roleRepository.findById(roleId);
        if (role == null) {
            throw new BusinessException(404, "角色不存在");
        }

        // 调用仓储层保存角色菜单关联关系
        roleRepository.assignMenus(roleId, menuIds);
    }

    /**
     * 为角色分配用户
     *
     * @param roleId  角色ID
     * @param userIds 用户ID列表
     */
    public void assignUsers(Long roleId, List<Long> userIds) {
        // 实现用户与角色的关联逻辑
        // TODO: 调用 UserRepository 保存 user_role 关联

        // 清除受影响用户的权限缓存
        if (userIds != null && !userIds.isEmpty()) {
            for (Long userId : userIds) {
                clearUserAuthCache(userId);
            }
        }
    }

    /**
     * 清除指定用户的权限缓存
     */
    private void clearUserAuthCache(Long userId) {
        String pattern = "auth:user:roles:" + userId + ":*";
        redisTemplate.delete(redisTemplate.keys(pattern));
        log.info("已清除用户权限缓存: userId={}", userId);
    }

    /**
     * 分页查询角色
     * 支持多条件组合查询（角色名称、角色编码、状态）
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 角色分页结果
     */
    public PageResult<RoleDTO> pageQuery(RolePageQueryReqDTO queryReqDTO) {
        IPage<Role> rolePage = roleRepository.pageQuery(queryReqDTO);

        List<RoleDTO> roleDTOList = rolePage.getRecords().stream()
                .map(RoleConvert.INSTANCE::roleToDTO)
                .collect(Collectors.toList());

        return PageResult.of(
                rolePage.getTotal(),
                rolePage.getPages(),
                (int) rolePage.getCurrent(),
                (int) rolePage.getSize(),
                roleDTOList
        );
    }
}
