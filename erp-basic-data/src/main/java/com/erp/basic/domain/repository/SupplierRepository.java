package com.erp.basic.domain.repository;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.basic.application.dto.req.SupplierPageQueryReqDTO;
import com.erp.basic.domain.entity.MaterialSupplierRelation;
import com.erp.basic.domain.entity.Supplier;

import java.util.List;

public interface SupplierRepository {

    void save(Supplier supplier);

    void update(Supplier supplier);

    void deleteById(Long id);

    Supplier findById(Long id);

    List<Supplier> findByStatus(Integer status);

    List<Supplier> findByTenantId(Long tenantId);

    List<Supplier> findAll();

    /**
     * 分页查询供应商
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 分页结果
     */
    IPage<Supplier> pageQuery(SupplierPageQueryReqDTO queryReqDTO);

    /**
     * 查询该供应商关联的所有物料关系列表
     *
     * @param supplierId 供应商ID
     * @return 物料供应关系列表（包含物料信息）
     */
    List<MaterialSupplierRelation> findMaterialRelationsBySupplierId(Long supplierId);

    /**
     * 根据关键词模糊查询供应商（支持编码和名称）
     *
     * @param keyword 查询关键词
     * @return 供应商列表
     */
    List<Supplier> findByKeyword(String keyword);
}
