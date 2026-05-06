package com.erp.basic.domain.repository;

import com.erp.basic.domain.dto.resp.MaterialSimpleRespDTO;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 物料缓存仓储接口
 * <p>提供物料批量查询结果的缓存能力</p>
 *
 * @author ERP Team
 */
public interface MaterialCacheRepository {

    /**
     * 缓存批量物料查询结果
     *
     * @param materialIds   物料ID列表
     * @param materials     物料信息Map
     * @param expireSeconds 过期时间（秒）
     */
    void cacheBatchMaterials(List<Long> materialIds, Map<Long, MaterialSimpleRespDTO> materials, long expireSeconds);

    /**
     * 获取缓存的批量物料查询结果
     *
     * @param materialIds 物料ID列表
     * @return 物料信息Map（缓存未命中返回 Optional.empty()）
     */
    Optional<Map<Long, MaterialSimpleRespDTO>> getBatchMaterials(List<Long> materialIds);

    /**
     * 清除指定物料的缓存
     * <p>注意：由于缓存键是ID组合，无法精确匹配，只能依赖TTL自动过期</p>
     *
     * @param materialId 物料ID
     */
    void evictMaterialCache(Long materialId);
}
