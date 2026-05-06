package com.erp.inventory.infrastructure.repository;

import com.erp.common.result.R;
import com.erp.inventory.domain.dto.MaterialInfoDTO;
import com.erp.inventory.domain.dto.WarehouseInfoDTO;
import com.erp.inventory.domain.repository.BasicDataRepository;
import com.erp.inventory.infrastructure.feign.BasicDataFeignClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 基础数据仓储实现（Feign）
 * <p>封装对basic-data服务的远程访问</p>
 *
 * @author ERP Team
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class BasicDataFeignRepository implements BasicDataRepository {

    private final BasicDataFeignClient basicDataFeignClient;

    @Override
    public Map<Long, MaterialInfoDTO> batchQueryMaterials(List<Long> materialIds) {
        if (materialIds == null || materialIds.isEmpty()) {
            return Collections.emptyMap();
        }

        try {
            R<Map<Long, MaterialInfoDTO>> result =
                    basicDataFeignClient.batchQueryMaterials(materialIds);

            if (result != null && result.getCode() == 200 && result.getData() != null) {
                return result.getData().entrySet().stream()
                        .collect(Collectors.toMap(
                                Map.Entry::getKey,
                                Map.Entry::getValue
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
    public Map<Long, WarehouseInfoDTO> batchQueryWarehouses(List<Long> warehouseIds) {
        if (warehouseIds == null || warehouseIds.isEmpty()) {
            return Collections.emptyMap();
        }

        try {
            R<Map<Long, WarehouseInfoDTO>> result =
                    basicDataFeignClient.batchQueryWarehouses(warehouseIds);

            if (result != null && result.getCode() == 200 && result.getData() != null) {
                return result.getData().entrySet().stream()
                        .collect(Collectors.toMap(
                                Map.Entry::getKey,
                                Map.Entry::getValue
                        ));
            }
            log.warn("批量查询仓库信息失败, result={}", result);
            return Collections.emptyMap();
        } catch (RuntimeException e) {
            log.error("调用基础数据服务批量查询仓库信息异常", e);
            return Collections.emptyMap();
        }
    }
}
