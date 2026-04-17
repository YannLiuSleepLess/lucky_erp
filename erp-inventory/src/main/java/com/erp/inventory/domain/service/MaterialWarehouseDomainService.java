package com.erp.inventory.domain.service;

import java.util.List;
import java.util.Map;

/**
 * 物料仓库领域服务接口
 * <p>封装与基础数据服务的交互,提供物料和仓库信息查询能力</p>
 * <p>符合 DDD 分层架构:应用层通过领域服务间接调用外部服务</p>
 *
 * @author ERP Team
 */
public interface MaterialWarehouseDomainService {

    /**
     * 批量查询物料信息
     *
     * @param materialIds 物料ID列表
     * @return Map<物料ID, 物料信息>,包含物料编码、名称、规格、单位等
     */
    Map<Long, MaterialInfo> batchQueryMaterials(List<Long> materialIds);

    /**
     * 批量查询仓库信息
     *
     * @param warehouseIds 仓库ID列表
     * @return Map<仓库ID, 仓库信息>,包含仓库编码、名称等
     */
    Map<Long, WarehouseInfo> batchQueryWarehouses(List<Long> warehouseIds);

    /**
     * 物料信息DTO
     */
    class MaterialInfo {
        private Long id;
        private String materialName;
        private String materialCode;
        private String spec;
        private String unit;

        public MaterialInfo() {
        }

        public MaterialInfo(Long id, String materialName, String materialCode, String spec, String unit) {
            this.id = id;
            this.materialName = materialName;
            this.materialCode = materialCode;
            this.spec = spec;
            this.unit = unit;
        }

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
     * 仓库信息DTO
     */
    class WarehouseInfo {
        private Long id;
        private String warehouseName;
        private String warehouseCode;

        public WarehouseInfo() {
        }

        public WarehouseInfo(Long id, String warehouseName, String warehouseCode) {
            this.id = id;
            this.warehouseName = warehouseName;
            this.warehouseCode = warehouseCode;
        }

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
