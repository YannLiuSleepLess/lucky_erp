package com.erp.auth.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.auth.application.dto.req.DeptPageQueryReqDTO;
import com.erp.auth.domain.entity.Dept;
import com.erp.auth.domain.repository.DeptRepository;
import com.erp.auth.infrastructure.convert.DeptPoConvert;
import com.erp.auth.infrastructure.mapper.DeptMapper;
import com.erp.auth.infrastructure.po.DeptPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 部门仓储实现
 * <p>基于MyBatis-Plus实现部门数据的持久化操作</p>
 */
@Repository
@RequiredArgsConstructor
public class DeptDBRepository implements DeptRepository {

    private final DeptMapper deptMapper;

    @Override
    public Dept save(Dept dept) {
        DeptPO po = DeptPoConvert.INSTANCE.deptToPO(dept);
        if (po.getId() == null) {
            deptMapper.insert(po);
        } else {
            deptMapper.updateById(po);
        }
        return DeptPoConvert.INSTANCE.deptPOToEntity(po);
    }

    @Override
    public void deleteById(Long id) {
        deptMapper.deleteById(id);
    }

    @Override
    public Dept findById(Long id) {
        DeptPO po = deptMapper.selectById(id);
        return po != null ? DeptPoConvert.INSTANCE.deptPOToEntity(po) : null;
    }

    @Override
    public List<Dept> findByParentId(Long parentId) {
        List<DeptPO> pos = deptMapper.selectList(null);
        return pos.stream()
                .filter(po -> parentId == null ? po.getParentId() == null : parentId.equals(po.getParentId()))
                .map(DeptPoConvert.INSTANCE::deptPOToEntity)
                .collect(Collectors.toList());
    }

    @Override
    public List<Dept> findAll() {
        List<DeptPO> pos = deptMapper.selectList(null);
        return pos.stream().map(DeptPoConvert.INSTANCE::deptPOToEntity).collect(Collectors.toList());
    }


    @Override
    public List<Dept> findByTenantId(Long tenantId) {
        QueryWrapper<DeptPO> wrapper = new QueryWrapper<>();
        wrapper.eq("tenant_id", tenantId);
        List<DeptPO> pos = deptMapper.selectList(wrapper);
        return pos.stream().map(DeptPoConvert.INSTANCE::deptPOToEntity).collect(Collectors.toList());
    }

    @Override
    public IPage<Dept> pageQuery(DeptPageQueryReqDTO queryReqDTO) {
        // 创建分页对象
        Page<DeptPO> page = new Page<>(queryReqDTO.getPageNum(), queryReqDTO.getPageSize());

        // 如果指定了部门名称，先查询匹配的部门ID及其所有子部门ID
        Set<Long> matchedDeptIds = new HashSet<>();
        if (StringUtils.hasText(queryReqDTO.getDeptName())) {
            matchedDeptIds = findMatchedDeptIds(queryReqDTO.getDeptName());
            if (matchedDeptIds.isEmpty()) {
                // 如果没有匹配的部门，返回空分页结果
                Page<Dept> emptyPage = new Page<>(queryReqDTO.getPageNum(), queryReqDTO.getPageSize(), 0);
                emptyPage.setRecords(Collections.emptyList());
                return emptyPage;
            }
        }

        // 构建查询条件
        LambdaQueryWrapper<DeptPO> wrapper = new LambdaQueryWrapper<>();

        // 如果有关联的部门ID，添加IN条件
        if (!matchedDeptIds.isEmpty()) {
            wrapper.in(DeptPO::getId, matchedDeptIds);
        }

        // 注意：不需要显式添加租户ID过滤条件
        // MyBatis-Plus多租户插件会自动为dept表添加 WHERE tenant_id = ? 条件

        // 应用排序
        applySorting(wrapper, queryReqDTO.getOrderBy(), queryReqDTO.getOrderDirection());

        // 执行分页查询
        IPage<DeptPO> poPage = deptMapper.selectPage(page, wrapper);

        // 转换为领域实体分页对象（基础设施层负责PO到实体的转换）
        Page<Dept> deptPage = new Page<>(poPage.getCurrent(), poPage.getSize(), poPage.getTotal());
        List<Dept> deptList = poPage.getRecords().stream()
                .map(po -> {
                    Dept dept = DeptPoConvert.INSTANCE.deptPOToEntity(po);
                    // 将PO的createTime设置到Dept实体中
                    dept.setCreateTime(po.getCreateTime());
                    return dept;
                })
                .collect(Collectors.toList());
        deptPage.setRecords(deptList);

        return deptPage;
    }

    /**
     * 查找匹配的部门ID及其所有子部门ID
     * 支持对部门名称及其父部门名称进行模糊查询
     *
     * @param deptName 部门名称关键字
     * @return 匹配的部门ID集合（包含子部门）
     */
    private Set<Long> findMatchedDeptIds(String deptName) {
        // 1. 先查询所有部门
        List<DeptPO> allDepts = deptMapper.selectList(null);
        if (allDepts == null || allDepts.isEmpty()) {
            return Collections.emptySet();
        }

        // 2. 找出直接匹配的部门ID（部门名称模糊匹配）
        Set<Long> directMatchedIds = allDepts.stream()
                .filter(dept -> dept.getDeptName() != null && dept.getDeptName().contains(deptName))
                .map(DeptPO::getId)
                .collect(Collectors.toSet());

        // 3. 对于每个匹配的部门，递归查找其所有子部门
        Set<Long> allMatchedIds = new HashSet<>(directMatchedIds);
        for (Long deptId : directMatchedIds) {
            findAllChildrenIds(deptId, allDepts, allMatchedIds);
        }

        return allMatchedIds;
    }

    /**
     * 递归查找所有子部门ID
     *
     * @param parentId  父部门ID
     * @param allDepts  所有部门列表
     * @param resultIds 结果ID集合
     */
    private void findAllChildrenIds(Long parentId, List<DeptPO> allDepts, Set<Long> resultIds) {
        for (DeptPO dept : allDepts) {
            if (parentId.equals(dept.getParentId()) && !resultIds.contains(dept.getId())) {
                resultIds.add(dept.getId());
                // 递归查找子部门的子部门
                findAllChildrenIds(dept.getId(), allDepts, resultIds);
            }
        }
    }

    /**
     * 应用排序条件
     *
     * @param wrapper        查询包装器
     * @param orderBy        排序字段
     * @param orderDirection 排序方向
     */
    private void applySorting(LambdaQueryWrapper<DeptPO> wrapper, String orderBy, String orderDirection) {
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
                    wrapper.orderByAsc(DeptPO::getCreateTime);
                } else {
                    wrapper.orderByDesc(DeptPO::getCreateTime);
                }
                break;
            case "updateTime":
                if (isAsc) {
                    wrapper.orderByAsc(DeptPO::getUpdateTime);
                } else {
                    wrapper.orderByDesc(DeptPO::getUpdateTime);
                }
                break;
            case "deptName":
                if (isAsc) {
                    wrapper.orderByAsc(DeptPO::getDeptName);
                } else {
                    wrapper.orderByDesc(DeptPO::getDeptName);
                }
                break;
            default:
                // 默认按创建时间倒序
                wrapper.orderByDesc(DeptPO::getCreateTime);
                break;
        }
    }
}
