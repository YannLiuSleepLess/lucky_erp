package com.erp.basic.domain.repository;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.basic.domain.dto.DefaultSupplierInfoDTO;
import com.erp.basic.domain.dto.req.MaterialPageQueryReqDTO;
import com.erp.basic.domain.entity.Material;

import java.util.List;

public interface MaterialRepository {

    void save(Material material);

    void update(Material material);

    void deleteById(Long id);

    Material findById(Long id);

    List<Material> findByCategoryId(Long categoryId);

    List<Material> findByStatus(Integer status);

    List<Material> findByTenantId(Long tenantId);

    List<Material> findAll();

    /**
     * 分页查询物料
     * 支持多条件组合查询（物料名称、物料编码、分类、品牌、状态）
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 物料分页数据
     */
    IPage<Material> pageQuery(MaterialPageQueryReqDTO queryReqDTO);

    /**
     * 根据关键词搜索物料
     * 在物料名称和物料编码中进行模糊匹配
     *
     * @param keyword 搜索关键词
     * @return 物料列表
     */
    List<Material> searchByKeyword(String keyword);

    /**
     * 查询使用该供应商作为默认供应商的已启用物料列表
     *
     * @param supplierId 供应商ID
     * @return 物料列表
     */
    List<Material> findByDefaultSupplierIdAndEnabled(Long supplierId);

    /**
     * 删除物料与供应商的关系
     *
     * @param materialId 物料ID
     * @param supplierId 供应商ID
     */
    void deleteSupplierRelation(Long materialId, Long supplierId);

    /**
     * 批量查询物料的默认供应信息
     * <p>使用SQL联表查询，一次性获取多个物料的默认供应商信息</p>
     *
     * @param materialIds 物料ID列表
     * @return 默认供应信息列表
     */
    List<DefaultSupplierInfoDTO> batchGetDefaultSupplierInfo(List<Long> materialIds);
}
