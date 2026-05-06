package com.erp.sale.infrastructure.repository;

import com.erp.common.result.R;
import com.erp.sale.domain.dto.MaterialInfoDTO;
import com.erp.sale.domain.repository.BasicDataRepository;
import com.erp.sale.infrastructure.feign.BasicDataFeignClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
    public String getCustomerName(Long customerId) {
        if (customerId == null) {
            return null;
        }
        try {
            R<String> result = basicDataFeignClient.getCustomerName(customerId);
            if (result != null && result.getCode() == 200 && result.getData() != null) {
                return result.getData();
            }
        } catch (RuntimeException e) {
            log.warn("查询客户名称失败，customerId={}", customerId, e);
        }
        return null;
    }

    @Override
    public String getWarehouseName(Long warehouseId) {
        if (warehouseId == null) {
            return null;
        }
        try {
            R<String> result = basicDataFeignClient.getWarehouseName(warehouseId);
            if (result != null && result.getCode() == 200 && result.getData() != null) {
                return result.getData();
            }
        } catch (RuntimeException e) {
            log.warn("查询仓库名称失败，warehouseId={}", warehouseId, e);
        }
        return null;
    }

    @Override
    public Map<String, MaterialInfoDTO> batchQueryMaterials(List<Long> materialIds) {
        if (materialIds == null || materialIds.isEmpty()) {
            return null;
        }
        try {
            R<Map<String, MaterialInfoDTO>> result =
                    basicDataFeignClient.batchQueryMaterials(materialIds);

            if (result != null && result.getCode() == 200 && result.getData() != null) {
                Map<String, MaterialInfoDTO> feignMap = result.getData();
                Map<String, MaterialInfoDTO> domainMap = new HashMap<>();

                for (Map.Entry<String, MaterialInfoDTO> entry : feignMap.entrySet()) {
                    MaterialInfoDTO feignDto = entry.getValue();
                    if (feignDto != null) {
                        MaterialInfoDTO domainDto = new MaterialInfoDTO();
                        domainDto.setId(feignDto.getId());
                        domainDto.setMaterialName(feignDto.getMaterialName());
                        domainDto.setMaterialCode(feignDto.getMaterialCode());
                        domainDto.setSpec(feignDto.getSpec());
                        domainDto.setUnit(feignDto.getUnit());
                        domainMap.put(entry.getKey(), domainDto);
                    }
                }
                return domainMap;
            }
        } catch (RuntimeException e) {
            log.warn("批量查询物料信息失败，materialIds={}", materialIds, e);
        }
        return null;
    }
}
