package com.erp.basic.application.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class MaterialRespDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long tenantId;
    private String materialName;
    private String materialCode;
    private String spec;
    private String unit;
    private BigDecimal price;
    private String category;
    private String brand;
    private BigDecimal purchaseReferencePrice;
    private BigDecimal saleReferencePrice;
    private String remark;
    private Integer status;
    private LocalDateTime createTime;
    private Long createdBy;

    /**
     * 供应商关系列表
     */
    private List<MaterialSupplierRelationDTO> supplierRelations;

    /**
     * 物料供应商关系DTO
     */
    @Data
    public static class MaterialSupplierRelationDTO implements Serializable {
        private static final long serialVersionUID = 1L;

        private Long id;
        private Long supplierId;
        private String supplierName;
        private BigDecimal supplyPrice;
        private Integer deliveryDays;
        private Integer isDefault;
        private Integer status;
    }
}
