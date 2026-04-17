package com.erp.inventory.infrastructure.service;

import com.erp.common.result.R;
import com.erp.inventory.domain.service.MaterialWarehouseDomainService;
import com.erp.inventory.infrastructure.feign.BasicDataFeignClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 物料仓库领域服务实现
 * <p>在基础设施层封装 Feign 客户端调用,对上层提供纯净的领域接口</p>
 * <p>职责:将外部服务的响应转换为领域对象,处理异常和空值情况</p>
 *
 * @author ERP Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MaterialWarehouseDomainServiceImpl implements MaterialWarehouseDomainService {

    private final BasicDataFeignClient basicDataFeignClient;

    @Override
    public Map<Long, MaterialInfo> batchQueryMaterials(List<Long> materialIds) {
        if (materialIds == null || materialIds.isEmpty()) {
            return Collections.emptyMap();
        }

        try {
            R<Map<Long, BasicDataFeignClient.MaterialInfoDTO>> result =
                    basicDataFeignClient.batchQueryMaterials(materialIds);

            if (result != null && result.getCode() == 200 && result.getData() != null) {
                // 将基础设施层的 DTO 转换为领域层的 MaterialInfo
                return result.getData().entrySet().stream()
                        .collect(Collectors.toMap(
                                Map.Entry::getKey,
                                entry -> convertToMaterialInfo(entry.getValue())
                        ));
            }
            log.warn("批量查询物料信息失败, result={}", result);
            return Collections.emptyMap();
        } catch (RuntimeException e) {
            log.error("调用基础数据服务批量查询物料信息异常", e);
            return Collections.emptyMap();
        }
    }

    @Override
    public Map<Long, WarehouseInfo> batchQueryWarehouses(List<Long> warehouseIds) {
        if (warehouseIds == null || warehouseIds.isEmpty()) {
            return Collections.emptyMap();
        }

        try {
            R<Map<Long, BasicDataFeignClient.WarehouseInfoDTO>> result =
                    basicDataFeignClient.batchQueryWarehouses(warehouseIds);

            if (result != null && result.getCode() == 200 && result.getData() != null) {
                // 将基础设施层的 DTO 转换为领域层的 WarehouseInfo
                return result.getData().entrySet().stream()
                        .collect(Collectors.toMap(
                                Map.Entry::getKey,
                                entry -> convertToWarehouseInfo(entry.getValue())
                        ));
            }
            log.warn("批量查询仓库信息失败, result={}", result);
            return Collections.emptyMap();
        } catch (RuntimeException e) {
            log.error("调用基础数据服务批量查询仓库信息异常", e);
            return Collections.emptyMap();
        }
    }

    /**
     * 将基础设施层 DTO 转换为领域层 MaterialInfo
     */
    private MaterialInfo convertToMaterialInfo(BasicDataFeignClient.MaterialInfoDTO dto) {
        if (dto == null) {
            return null;
        }
        MaterialInfo info = new MaterialInfo();
        info.setId(dto.getId());
        info.setMaterialName(dto.getMaterialName());
        info.setMaterialCode(dto.getMaterialCode());
        info.setSpec(dto.getSpec());
        info.setUnit(dto.getUnit());
        return info;
    }

    /**
     * 将基础设施层 DTO 转换为领域层 WarehouseInfo
     */
    private WarehouseInfo convertToWarehouseInfo(BasicDataFeignClient.WarehouseInfoDTO dto) {
        if (dto == null) {
            return null;
        }
        WarehouseInfo info = new WarehouseInfo();
        info.setId(dto.getId());
        info.setWarehouseName(dto.getWarehouseName());
        info.setWarehouseCode(dto.getWarehouseCode());
        return info;
    }
}
