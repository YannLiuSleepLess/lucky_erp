package com.erp.basic.infrastructure.repository;

import com.erp.basic.domain.dto.resp.MaterialSimpleRespDTO;
import com.erp.basic.domain.repository.MaterialCacheRepository;
import com.erp.common.redis.RedisService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 基于 Redis Hash 的物料缓存仓储实现
 * <p>使用 Hash 结构存储单个物料信息，支持精确删除和批量操作</p>
 * <p>缓存结构：HSET material:simple {materialId} {json_value}</p>
 *
 * @author ERP Team
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class MaterialCacheRedisRepository implements MaterialCacheRepository {

    private static final String MATERIAL_HASH_KEY = "material:simple";
    private static final long DEFAULT_TTL = 300; // 5分钟

    private final RedisService redisService;
    private final ObjectMapper objectMapper;

    @Override
    public void cacheBatchMaterials(List<Long> materialIds, Map<Long, MaterialSimpleRespDTO> materials, long expireSeconds) {
        if (materials == null || materials.isEmpty()) {
            return;
        }

        try {
            // 转换为 String-String Map
            Map<String, String> hashData = new HashMap<>();
            for (Map.Entry<Long, MaterialSimpleRespDTO> entry : materials.entrySet()) {
                String field = String.valueOf(entry.getKey());
                String jsonValue = objectMapper.writeValueAsString(entry.getValue());
                hashData.put(field, jsonValue);
            }

            // 使用 Pipeline 批量写入 Hash
            redisService.hSetAll(MATERIAL_HASH_KEY, hashData);

            // 设置整个 Hash 的过期时间（刷新 TTL）
            long ttl = expireSeconds > 0 ? expireSeconds : DEFAULT_TTL;
            redisService.hExpire(MATERIAL_HASH_KEY, ttl);

            log.debug("物料批量缓存已写入, size={}, ttl={}s", materials.size(), ttl);

        } catch (Exception e) {
            log.error("缓存物料批量查询结果失败", e);
        }
    }

    @Override
    public Optional<Map<Long, MaterialSimpleRespDTO>> getBatchMaterials(List<Long> materialIds) {
        if (materialIds.isEmpty()) {
            return Optional.empty();
        }

        try {
            // 将 Long 列表转换为 String 列表
            List<String> hashKeys = materialIds.stream()
                    .map(String::valueOf)
                    .collect(Collectors.toList());

            // 批量获取 Hash 字段
            Map<String, String> hashData = redisService.hGetAll(MATERIAL_HASH_KEY, hashKeys);

            // 反序列化为 DTO
            Map<Long, MaterialSimpleRespDTO> result = new HashMap<>();
            for (Map.Entry<String, String> entry : hashData.entrySet()) {
                try {
                    Long materialId = Long.parseLong(entry.getKey());
                    MaterialSimpleRespDTO dto = objectMapper.readValue(
                            entry.getValue(),
                            MaterialSimpleRespDTO.class
                    );
                    result.put(materialId, dto);
                } catch (Exception e) {
                    log.warn("反序列化物料 {} 缓存失败", entry.getKey(), e);
                    // 删除损坏的缓存
                    redisService.hDelete(MATERIAL_HASH_KEY, entry.getKey());
                }
            }

            if (!result.isEmpty()) {
                log.debug("命中物料缓存, size={}/{}", result.size(), materialIds.size());
            }

            return result.isEmpty() ? Optional.empty() : Optional.of(result);

        } catch (Exception e) {
            log.error("批量查询物料缓存失败", e);
            return Optional.empty();
        }
    }

    @Override
    public void evictMaterialCache(Long materialId) {
        // 精确删除 Hash 中的指定 field
        redisService.hDelete(MATERIAL_HASH_KEY, String.valueOf(materialId));
        log.debug("已清除物料 {} 的缓存", materialId);
    }
}
