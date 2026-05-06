package com.erp.purchase.infrastructure.repository;

import com.erp.common.result.R;
import com.erp.purchase.domain.dto.DefaultSupplierInfoDTO;
import com.erp.purchase.domain.dto.MaterialInfoDTO;
import com.erp.purchase.domain.repository.BasicDataRepository;
import com.erp.purchase.infrastructure.feign.BasicDataFeignClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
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
    public Long getDefaultSupplierId(Long materialId) {
        try {
            R<Long> result = basicDataFeignClient.getDefaultSupplierId(materialId);
            if (result != null && result.getCode() == 200) {
                return result.getData();
            }
            log.warn("查询物料默认供应商失败, materialId={}, result={}", materialId, result);
            return null;
        } catch (RuntimeException e) {
            log.error("调用基础数据服务查询默认供应商异常, materialId={}", materialId, e);
            return null;
        }
    }

    @Override
    public BigDecimal getSupplyPrice(Long materialId, Long supplierId) {
        try {
            R<BigDecimal> result = basicDataFeignClient.getSupplyPrice(materialId, supplierId);
            if (result != null && result.getCode() == 200) {
                return result.getData();
            }
            log.warn("查询物料供应价格失败, materialId={}, supplierId={}, result={}", materialId, supplierId, result);
            return null;
        } catch (RuntimeException e) {
            log.error("调用基础数据服务查询供应价格异常, materialId={}, supplierId={}", materialId, supplierId, e);
            return null;
        }
    }

    @Override
    public List<Long> validateMaterialSupplier(List<Long> materialIds, Long supplierId) {
        try {
            R<List<Long>> result = basicDataFeignClient.validateMaterialSupplier(materialIds, supplierId);
            if (result != null && result.getCode() == 200 && result.getData() != null) {
                return result.getData();
            }
            log.warn("校验物料-供应商关系失败, supplierId={}, result={}", supplierId, result);
            return Collections.emptyList();
        } catch (RuntimeException e) {
            log.error("调用基础数据服务校验物料-供应商关系异常, supplierId={}", supplierId, e);
            return Collections.emptyList();
        }
    }

    @Override
    public Map<Long, MaterialInfoDTO> batchQueryMaterials(List<Long> materialIds) {
        if (materialIds == null || materialIds.isEmpty()) {
            return Collections.emptyMap();
        }

        try {
            R<Map<Long, BasicDataFeignClient.MaterialInfoDTO>> result = basicDataFeignClient.batchQueryMaterials(materialIds);

            if (result != null && result.getCode() == 200 && result.getData() != null) {
                Map<Long, BasicDataFeignClient.MaterialInfoDTO> dataMap = result.getData();
                return dataMap.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, entry -> convertToMaterialInfoDTO(entry.getValue())));
            }
            log.warn("批量查询物料信息失败, result={}", result);
            return Collections.emptyMap();
        } catch (RuntimeException e) {
            log.error("调用基础数据服务批量查询物料信息异常", e);
            return Collections.emptyMap();
        }
    }

    @Override
    public Map<Long, DefaultSupplierInfoDTO> batchGetDefaultSupplierInfo(List<Long> materialIds) {
        if (materialIds == null || materialIds.isEmpty()) {
            return java.util.Collections.emptyMap();
        }
        try {
            R<Map<Long, DefaultSupplierInfoDTO>> result = basicDataFeignClient.batchGetDefaultSupplierInfo(materialIds);
            if (result != null && result.getCode() == 200 && result.getData() != null) {
                Map<Long, DefaultSupplierInfoDTO> dataMap = result.getData();
                return dataMap.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
            }
            log.warn("批量查询物料默认供应信息失败, result={}", result);
            return java.util.Collections.emptyMap();
        } catch (RuntimeException e) {
            log.error("调用基础数据服务批量查询默认供应信息异常", e);
            return java.util.Collections.emptyMap();
        }
    }

    @Override
    public String getSupplierName(Long supplierId) {
        if (supplierId == null) {
            return null;
        }
        try {
            R<String> result = basicDataFeignClient.getSupplierName(supplierId);
            if (result != null && result.getCode() == 200) {
                return result.getData();
            }
            log.warn("查询供应商名称失败, supplierId={}, result={}", supplierId, result);
            return null;
        } catch (RuntimeException e) {
            log.error("调用基础数据服务查询供应商名称异常, supplierId={}", supplierId, e);
            return null;
        }
    }

    @Override
    public String getWarehouseName(Long warehouseId) {
        if (warehouseId == null) {
            return null;
        }
        try {
            R<String> result = basicDataFeignClient.getWarehouseName(warehouseId);
            if (result != null && result.getCode() == 200) {
                return result.getData();
            }
            log.warn("查询仓库名称失败, warehouseId={}, result={}", warehouseId, result);
            return null;
        } catch (RuntimeException e) {
            log.error("调用基础数据服务查询仓库名称异常, warehouseId={}", warehouseId, e);
            return null;
        }
    }

    /**
     * 将基础设施层 DTO 转换为应用层 MaterialInfoDTO
     */
    private MaterialInfoDTO convertToMaterialInfoDTO(BasicDataFeignClient.MaterialInfoDTO dto) {
        if (dto == null) {
            return null;
        }
        MaterialInfoDTO info = new MaterialInfoDTO();
        info.setId(dto.getId());
        info.setMaterialName(dto.getMaterialName());
        info.setMaterialCode(dto.getMaterialCode());
        info.setSpec(dto.getSpec());
        info.setUnit(dto.getUnit());
        return info;
    }
}
