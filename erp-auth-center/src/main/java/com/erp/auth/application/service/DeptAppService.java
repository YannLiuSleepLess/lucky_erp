package com.erp.auth.application.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.auth.application.assembler.DeptConvert;
import com.erp.auth.application.dto.DeptDTO;
import com.erp.auth.application.dto.DeptItemDTO;
import com.erp.auth.application.dto.req.DeptPageQueryReqDTO;
import com.erp.auth.domain.entity.Dept;
import com.erp.auth.domain.entity.User;
import com.erp.auth.domain.repository.DeptRepository;
import com.erp.auth.domain.repository.UserRepository;
import com.erp.auth.exception.AuthErrorCodeEnum;
import com.erp.common.exception.BusinessException;
import com.erp.common.result.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 部门应用服务
 * 负责部门管理的业务流程编排
 *
 * @author ERP Team
 */
@Service
@RequiredArgsConstructor
public class DeptAppService {

    private final DeptRepository deptRepository;
    private final UserRepository userRepository;

    /**
     * 保存部门信息
     *
     * @param dto 部门数据传输对象
     * @return 保存后的部门数据传输对象
     */
    public DeptDTO save(DeptDTO dto) {
        Dept dept = DeptConvert.INSTANCE.deptDTOToEntityConvert(dto);
        dept = deptRepository.save(dept);
        return DeptConvert.INSTANCE.deptToDTO(dept);
    }

    /**
     * 根据ID删除部门
     * 删除前会校验：
     * 1. 部门是否存在
     * 2. 部门下是否有子部门
     * 3. 部门下是否有用户
     *
     * @param id 部门ID
     * @throws BusinessException 当部门不存在、有子部门或有用户时抛出业务异常
     */
    public void deleteById(Long id) {
        // 1. 校验部门是否存在
        Dept dept = deptRepository.findById(id);
        if (dept == null) {
            throw new BusinessException(AuthErrorCodeEnum.DEPT_NOT_FOUND);
        }

        // 2. 校验部门下是否有子部门
        List<Dept> children = deptRepository.findByParentId(id);
        if (children != null && !children.isEmpty()) {
            throw new BusinessException(AuthErrorCodeEnum.DEPT_HAS_CHILDREN);
        }

        // 3. 校验部门下是否有用户
        List<User> users = userRepository.findByDeptId(id);
        if (users != null && !users.isEmpty()) {
            throw new BusinessException(AuthErrorCodeEnum.DEPT_HAS_USERS);
        }

        // 4. 执行删除
        deptRepository.deleteById(id);
    }

    /**
     * 根据ID查询部门信息
     *
     * @param id 部门ID
     * @return 部门数据传输对象，不存在则返回null
     */
    public DeptDTO findById(Long id) {
        Dept dept = deptRepository.findById(id);
        return dept != null ? DeptConvert.INSTANCE.deptToDTO(dept) : null;
    }

    /**
     * 根据父部门ID查询子部门列表
     *
     * @param parentId 父部门ID
     * @return 子部门数据传输对象列表
     */
    public List<DeptDTO> findByParentId(Long parentId) {
        List<Dept> depts = deptRepository.findByParentId(parentId);
        return depts.stream().map(DeptConvert.INSTANCE::deptToDTO).collect(Collectors.toList());
    }

    /**
     * 查询所有部门列表
     *
     * @return 部门数据传输对象列表
     */
    public List<DeptDTO> findAll() {
        List<Dept> depts = deptRepository.findAll();
        return depts.stream().map(DeptConvert.INSTANCE::deptToDTO).collect(Collectors.toList());
    }

    /**
     * 分页查询部门
     * 支持按部门名称模糊查询，同时查询部门及其所有子部门
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 部门分页结果
     */
    public PageResult<DeptItemDTO> pageQuery(DeptPageQueryReqDTO queryReqDTO) {
        IPage<Dept> deptPage = deptRepository.pageQuery(queryReqDTO);

        // 转换部门列表为ItemDTO（从领域实体获取）
        List<DeptItemDTO> itemList = deptPage.getRecords().stream()
                .map(dept -> {
                    DeptItemDTO itemDTO = new DeptItemDTO();
                    itemDTO.setId(dept.getId());
                    if (dept.getDeptInfo() != null) {
                        itemDTO.setDeptName(dept.getDeptInfo().getDeptName());
                        itemDTO.setManager(dept.getDeptInfo().getManager());
                        itemDTO.setContact(dept.getDeptInfo().getContact());
                        itemDTO.setParentId(dept.getDeptInfo().getParentId());
                    }
                    // 从领域实体获取createTime
                    itemDTO.setCreateTime(dept.getCreateTime());
                    return itemDTO;
                })
                .collect(Collectors.toList());

        return PageResult.of(
                deptPage.getTotal(),
                deptPage.getPages(),
                (int) deptPage.getCurrent(),
                (int) deptPage.getSize(),
                itemList
        );
    }


}
