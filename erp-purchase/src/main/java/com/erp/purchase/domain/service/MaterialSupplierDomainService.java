package com.erp.purchase.domain.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 物料供应商领域服务接口
 * <p>封装与基础数据服务的交互,提供物料-供应商相关查询能力</p>
 * <p>符合 DDD 分层架构:应用层通过领域服务间接调用外部服务</p>
 *
 * @author ERP Team
 */
public interface MaterialSupplierDomainService {

    /**
     * 查询物料的默认供应商ID
     *
     * @param materialId 物料ID
     * @return 默认供应商ID,未配置则返回null
     */
    Long getDefaultSupplierId(Long materialId);

    /**
     * 查询物料对指定供应商的供应价格
     *
     * @param materialId 物料ID
     * @param supplierId 供应商ID
     * @return 供应价格,未配置则返回null
     */
    BigDecimal getSupplyPrice(Long materialId, Long supplierId);

    /**
     * 批量校验物料-供应商关系
     *
     * @param materialIds 物料ID列表
     * @param supplierId  供应商ID
     * @return 无效的物料ID列表,全部有效则返回空列表
     */
    List<Long> validateMaterialSupplier(List<Long> materialIds, Long supplierId);

    /**
     * 批量查询物料信息
     *
     * @param materialIds 物料ID列表
     * @return Map<物料ID, 物料信息>,包含物料编码、名称、规格、单位等
     */
    Map<Long, MaterialInfo> batchQueryMaterials(List<Long> materialIds);

    /**
     * 查询供应商名称
     *
     * @param supplierId 供应商ID
     * @return 供应商名称,未找到则返回null
     */
    String getSupplierName(Long supplierId);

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
}
