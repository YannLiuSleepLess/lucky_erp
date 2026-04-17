package com.erp.basic.domain.repository;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.basic.application.dto.req.WarehousePageQueryReqDTO;
import com.erp.basic.domain.entity.Warehouse;

import java.util.List;

public interface WarehouseRepository {

    void save(Warehouse warehouse);

    void update(Warehouse warehouse);

    void deleteById(Long id);

    Warehouse findById(Long id);

    List<Warehouse> findByStatus(Integer status);

    List<Warehouse> findByManagerId(Long managerId);

    List<Warehouse> findByTenantId(Long tenantId);

    List<Warehouse> findAll();

    /**
     * 分页查询仓库
     * 支持多条件组合查询（仓库名称、状态）
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 仓库分页数据
     */
    IPage<Warehouse> pageQuery(WarehousePageQueryReqDTO queryReqDTO);
}
