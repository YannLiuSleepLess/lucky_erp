package com.erp.basic.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.erp.basic.domain.dto.DefaultSupplierInfoDTO;
import com.erp.basic.infrastructure.po.MaterialSupplierRelationPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 物料供应商关系Mapper
 */
@Mapper
public interface MaterialSupplierRelationMapper extends BaseMapper<MaterialSupplierRelationPO> {

    /**
     * 根据物料ID查询供应商关系列表
     *
     * @param materialId 物料ID
     * @return 供应商关系列表
     */
    List<MaterialSupplierRelationPO> selectByMaterialId(@Param("materialId") Long materialId);

    /**
     * 根据物料ID删除所有供应商关系
     *
     * @param materialId 物料ID
     * @return 删除的记录数
     */
    int deleteByMaterialId(@Param("materialId") Long materialId);

    /**
     * 批量查询物料的默认供应信息
     * <p>联表查询：material + material_supplier_relation + supplier</p>
     *
     * @param materialIds 物料ID列表
     * @param tenantId    租户ID
     * @return 默认供应信息列表
     */
    List<DefaultSupplierInfoDTO> batchGetDefaultSupplierInfo(@Param("materialIds") List<Long> materialIds,
                                                             @Param("tenantId") Long tenantId);
}
