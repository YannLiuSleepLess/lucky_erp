package com.erp.auth.application.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.auth.application.assembler.UserConvert;
import com.erp.auth.domain.dto.UserDTO;
import com.erp.auth.domain.dto.req.UserPageQueryReqDTO;
import com.erp.auth.domain.entity.Dept;
import com.erp.auth.domain.entity.User;
import com.erp.auth.domain.entity.valueobject.LoginInfo;
import com.erp.auth.domain.repository.DeptRepository;
import com.erp.auth.domain.repository.UserRepository;
import com.erp.auth.infrastructure.util.PasswordEncoderUtil;
import com.erp.common.exception.BusinessException;
import com.erp.common.result.PageResult;
import com.erp.common.tenant.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户应用服务
 * 负责用户相关的业务流程编排
 *
 * @author ERP Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserAppService {

    private final UserRepository userRepository;
    private final DeptRepository deptRepository;

    @Value("${auth.default-password:123456}")
    private String defaultPassword;

    /**
     * 保存用户信息
     * 包括用户新增、角色分配、权限绑定和租户关联等业务流程
     * 注意：用户表现在已启用租户隔离，会自动使用当前登录用户的租户ID
     * 注意：修改用户时不允许修改密码
     *
     * @param dto 用户数据传输对象
     * @return 保存后的用户数据传输对象
     */
    public UserDTO save(UserDTO dto) {
        // 判断是新增还是更新
        boolean isUpdate = dto.getId() != null;

        // 账号格式校验（仅允许字母、数字、下划线）
        if (StringUtils.hasText(dto.getAccount()) && !dto.getAccount().matches("^[a-zA-Z0-9_]+$")) {
            throw new BusinessException(400, "账号格式不正确，仅允许字母、数字和下划线");
        }

        if (isUpdate) {
            // 更新操作：先查询原用户信息
            User existingUser = userRepository.findById(dto.getId());
            if (existingUser == null) {
                throw new BusinessException(404, "用户不存在");
            }

            // 更新时不允许修改密码，将DTO中的密码置为null
            if (StringUtils.hasText(dto.getPassword())) {
                log.warn("尝试修改用户 [{}] 的密码，已忽略该操作", dto.getAccount());
                dto.setPassword(null);
            }

            // 保留原有的加密密码
            if (existingUser.getLoginInfo() != null) {
                String existingPassword = existingUser.getLoginInfo().getPassword();
                if (StringUtils.hasText(existingPassword)) {
                    dto.setPassword(existingPassword);
                }
            }
        } else {
            // 新增操作：获取当前租户ID（从 TenantContextHolder 中获取）
            Long currentTenantId = TenantContextHolder.getTenantId();
            if (currentTenantId == null) {
                throw new BusinessException(400, "无法获取当前租户信息，请重新登录");
            }

            // 设置租户ID（MyBatis-Plus 会自动使用这个值进行租户隔离）
            dto.setTenantId(currentTenantId);
            log.debug("创建用户，自动设置租户ID: {}", currentTenantId);

            // 如果提供了密码，进行BCrypt加密
            if (StringUtils.hasText(dto.getPassword())) {
                log.debug("对用户 [{}] 的密码进行BCrypt加密", dto.getAccount());
                String encodedPassword = PasswordEncoderUtil.encode(dto.getPassword());
                dto.setPassword(encodedPassword);
                log.debug("密码加密完成");
            } else {
                log.debug("未提供密码，跳过加密（可能是更新操作）");
            }
        }

        User user = UserConvert.INSTANCE.userDTOToEntityConvert(dto);
        user = userRepository.save(user);

        // 处理角色分配（单角色模型）
        if (dto.getRoleId() != null) {
            userRepository.assignRole(user.getId(), dto.getRoleId());
            log.info("为用户 [{}] 分配角色: roleId={}", user.getId(), dto.getRoleId());
        }

        return UserConvert.INSTANCE.userToDTO(user);
    }

    /**
     * 根据ID删除用户
     *
     * @param id 用户ID
     */
    public void deleteById(Long id) {
        userRepository.deleteById(id);
    }

    /**
     * 重置用户密码
     * 将指定用户的密码重置为配置的默认密码
     *
     * @param id 用户ID
     * @throws BusinessException 当用户不存在时抛出业务异常
     */
    public void resetPassword(Long id) {
        // 查询用户是否存在
        User user = userRepository.findById(id);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }

        // 将密码重置为配置的默认密码并进行BCrypt加密
        String encodedPassword = PasswordEncoderUtil.encode(defaultPassword);
        log.info("重置用户 [{}] (ID: {}) 的密码为默认密码", user.getLoginInfo() != null ? user.getLoginInfo().getAccount() : "unknown", id);

        // 由于LoginInfo是不可变对象，需要创建新的LoginInfo实例
        if (user.getLoginInfo() != null) {
            LoginInfo newLoginInfo = new LoginInfo(
                    user.getLoginInfo().getAccount(),
                    encodedPassword,
                    user.getLoginInfo().getLoginStatus()
            );
            user.setLoginInfo(newLoginInfo);
        }
        userRepository.save(user);
    }

    /**
     * 根据ID查询用户信息
     *
     * @param id 用户ID
     * @return 用户数据传输对象，不存在则返回null
     */
    public UserDTO findById(Long id) {
        User user = userRepository.findById(id);
        if (user == null) {
            return null;
        }

        UserDTO userDTO = UserConvert.INSTANCE.userToDTO(user);

        // 查询并设置用户关联的角色ID（单角色模型取第一个）
        List<Long> roleIds = userRepository.findRoleIdsByUserId(user.getId());
        if (roleIds != null && !roleIds.isEmpty()) {
            userDTO.setRoleId(roleIds.get(0));
        }

        // 根据deptId查询部门名称
        if (user.getDeptId() != null) {
            Dept dept = deptRepository.findById(user.getDeptId());
            if (dept != null && dept.getDeptInfo() != null) {
                userDTO.setDeptName(dept.getDeptInfo().getDeptName());
            }
        }

        return userDTO;
    }

    /**
     * 根据账号查询用户信息
     *
     * @param account 账号
     * @return 用户数据传输对象，不存在则返回null
     */
    public UserDTO findByAccount(String account) {
        User user = userRepository.findByAccount(account);
        if (user == null) {
            return null;
        }

        UserDTO userDTO = UserConvert.INSTANCE.userToDTO(user);

        // 根据deptId查询部门名称
        if (user.getDeptId() != null) {
            Dept dept = deptRepository.findById(user.getDeptId());
            if (dept != null && dept.getDeptInfo() != null) {
                userDTO.setDeptName(dept.getDeptInfo().getDeptName());
            }
        }

        return userDTO;
    }

    /**
     * 根据角色ID查询用户列表
     *
     * @param roleId 角色ID
     * @return 用户数据传输对象列表
     */
    public List<UserDTO> findByRoleId(Long roleId) {
        List<User> users = userRepository.findByRoleId(roleId);
        return users.stream().map(UserConvert.INSTANCE::userToDTO).collect(Collectors.toList());
    }

    /**
     * 根据租户ID查询用户列表
     *
     * @param tenantId 租户ID
     * @return 用户数据传输对象列表
     */
    public List<UserDTO> findByTenantId(Long tenantId) {
        List<User> users = userRepository.findByTenantId(tenantId);
        return users.stream().map(UserConvert.INSTANCE::userToDTO).collect(Collectors.toList());
    }

    /**
     * 分页查询用户
     * 支持多条件组合查询，不受多租户限制，可查询所有租户下的用户数据
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 用户分页结果
     */
    public PageResult<UserDTO> pageQuery(UserPageQueryReqDTO queryReqDTO) {
        IPage<User> userPage = userRepository.pageQuery(queryReqDTO);

        List<UserDTO> userDTOList = userPage.getRecords().stream()
                .map(user -> {
                    UserDTO userDTO = UserConvert.INSTANCE.userToDTO(user);
                    // 根据deptId查询部门名称
                    if (user.getDeptId() != null) {
                        Dept dept = deptRepository.findById(user.getDeptId());
                        if (dept != null && dept.getDeptInfo() != null) {
                            userDTO.setDeptName(dept.getDeptInfo().getDeptName());
                        }
                    }
                    return userDTO;
                })
                .collect(Collectors.toList());

        return PageResult.of(
                userPage.getTotal(),
                userPage.getPages(),
                (int) userPage.getCurrent(),
                (int) userPage.getSize(),
                userDTOList
        );
    }

    /**
     * 根据关键词条件查询用户（支持用户名和账号模糊查询）
     * 不传关键词则查询全部，限制返回20条
     *
     * @param keyword 查询关键词（可选）
     * @return 用户列表（最多20条）
     */
    public List<UserDTO> queryUsersByKeyword(String keyword) {
        List<User> users;

        if (keyword == null || keyword.trim().isEmpty()) {
            // 不传关键词，查询全部，限制20条
            users = userRepository.findByTenantId(TenantContextHolder.getTenantId());
            if (users.size() > 20) {
                users = users.subList(0, 20);
            }
        } else {
            // 传关键词，按条件查询，限制20条
            users = userRepository.findByKeyword(keyword.trim());
            if (users.size() > 20) {
                users = users.subList(0, 20);
            }
        }

        return users.stream()
                .map(user -> {
                    UserDTO userDTO = UserConvert.INSTANCE.userToDTO(user);
                    // 根据deptId查询部门名称
                    if (user.getDeptId() != null) {
                        Dept dept = deptRepository.findById(user.getDeptId());
                        if (dept != null && dept.getDeptInfo() != null) {
                            userDTO.setDeptName(dept.getDeptInfo().getDeptName());
                        }
                    }
                    return userDTO;
                })
                .collect(Collectors.toList());
    }
}
