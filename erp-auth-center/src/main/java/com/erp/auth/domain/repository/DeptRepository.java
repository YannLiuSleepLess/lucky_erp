package com.erp.auth.domain.repository;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.auth.application.dto.req.DeptPageQueryReqDTO;
import com.erp.auth.domain.entity.Dept;

import java.util.List;

public interface DeptRepository {
    Dept save(Dept dept);

    void deleteById(Long id);

    Dept findById(Long id);

    List<Dept> findByParentId(Long parentId);

    List<Dept> findAll();

    List<Dept> findByTenantId(Long tenantId);

    /**
     * 分页查询部门
     * 支持按部门名称模糊查询，同时查询部门及其所有子部门
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 部门实体分页数据
     */
    IPage<Dept> pageQuery(DeptPageQueryReqDTO queryReqDTO);
}