package com.erp.inventory.infrastructure.feign;

import com.erp.common.result.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * 基础数据服务Feign客户端
 * 用于库存服务调用基础数据服务获取物料和仓库信息
 *
 * @author ERP Team
 */
@FeignClient(name = "erp-basic-data", path = "/api/basic")
public interface BasicDataFeignClient {

    /**
     * 批量查询物料信息
     *
     * @param materialIds 物料ID列表
     * @return Map<物料ID, 物料信息DTO>
     */
    @GetMapping("/material/batch-query")
    R<Map<Long, MaterialInfoDTO>> batchQueryMaterials(@RequestParam("materialIds") List<Long> materialIds);

    /**
     * 批量查询仓库信息
     *
     * @param warehouseIds 仓库ID列表
     * @return Map<仓库ID, 仓库信息DTO>
     */
    @GetMapping("/warehouse/batch-query")
    R<Map<Long, WarehouseInfoDTO>> batchQueryWarehouses(@RequestParam("warehouseIds") List<Long> warehouseIds);

    /**
     * 物料信息DTO（简化版，仅包含库存列表需要的字段）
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

    /**
     * 仓库信息DTO（简化版，仅包含库存列表需要的字段）
     */
    class WarehouseInfoDTO {
        private Long id;
        private String warehouseName;
        private String warehouseCode;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getWarehouseName() {
            return warehouseName;
        }

        public void setWarehouseName(String warehouseName) {
            this.warehouseName = warehouseName;
        }

        public String getWarehouseCode() {
            return warehouseCode;
        }

        public void setWarehouseCode(String warehouseCode) {
            this.warehouseCode = warehouseCode;
        }
    }
}
