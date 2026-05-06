package com.erp.purchase.infrastructure.feign;

import com.erp.common.result.R;
import com.erp.purchase.domain.dto.DefaultSupplierInfoDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 基础数据服务Feign客户端
 */
@FeignClient(name = "erp-basic-data", path = "/api/basic")
public interface BasicDataFeignClient {

    /**
     * 查询物料的默认供应商ID
     *
     * @param materialId 物料ID
     * @return 默认供应商ID
     */
    @GetMapping("/material/default-supplier")
    R<Long> getDefaultSupplierId(@RequestParam("materialId") Long materialId);

    /**
     * 查询物料与供应商的供应价格
     *
     * @param materialId 物料ID
     * @param supplierId 供应商ID
     * @return 供应价格
     */
    @GetMapping("/material/supplier-price")
    R<BigDecimal> getSupplyPrice(@RequestParam("materialId") Long materialId,
                                 @RequestParam("supplierId") Long supplierId);

    /**
     * 批量校验物料是否可用指定供应商
     *
     * @param materialIds 物料ID列表
     * @param supplierId  供应商ID
     * @return 不可用的物料ID列表(空表示全部可用)
     */
    @GetMapping("/material/validate-supplier")
    R<List<Long>> validateMaterialSupplier(@RequestParam("materialIds") List<Long> materialIds,
                                           @RequestParam("supplierId") Long supplierId);

    /**
     * 批量查询物料信息
     *
     * @param materialIds 物料ID列表
     * @return Map<物料ID, 物料信息>
     */
    @GetMapping("/material/batch-query")
    R<Map<Long, MaterialInfoDTO>> batchQueryMaterials(@RequestParam("materialIds") List<Long> materialIds);

    /**
     * 批量查询物料的默认供应信息
     *
     * @param materialIds 物料ID列表
     * @return Map<物料ID, 默认供应信息>
     */
    @GetMapping("/material/batch-default-supplier-info")
    R<Map<Long, DefaultSupplierInfoDTO>> batchGetDefaultSupplierInfo(@RequestParam("materialIds") List<Long> materialIds);

    /**
     * 查询供应商名称
     *
     * @param supplierId 供应商ID
     * @return 供应商名称
     */
    @GetMapping("/supplier/name")
    R<String> getSupplierName(@RequestParam("supplierId") Long supplierId);

    /**
     * 查询仓库名称
     *
     * @param warehouseId 仓库ID
     * @return 仓库名称
     */
    @GetMapping("/warehouse/name")
    R<String> getWarehouseName(@RequestParam("warehouseId") Long warehouseId);

    /**
     * 物料信息DTO（简化版，供其他服务调用）
     */
    class MaterialInfoDTO {
        private Long id;
        private String materialName;
        private String materialCode;
        private String spec;
        private String unit;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getMaterialName() {
            return materialName;
        }

        public void setMaterialName(String materialName) {
            this.materialName = materialName;
        }

        public String getMaterialCode() {
            return materialCode;
        }

        public void setMaterialCode(String materialCode) {
            this.materialCode = materialCode;
        }

        public String getSpec() {
            return spec;
        }

        public void setSpec(String spec) {
            this.spec = spec;
        }

        public String getUnit() {
            return unit;
        }

        public void setUnit(String unit) {
            this.unit = unit;
        }
    }
}
