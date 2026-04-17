package com.erp.basic.application.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class SupplierRespDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long tenantId;
    private String supplierName;
    private String supplierCode;
    private String mainCategory;
    private String settlementMethod;
    private String supplyCycle;
    private String taxpayerType;
    private String contactPerson;
    private String contactPhone;
    private String address;
    private String creditRating;
    private String unifiedSocialCreditCode;
    private Integer status;
    private LocalDateTime createTime;
    private Long createdBy;

    /**
     * 物料关系列表
     */
    private List<SupplierMaterialRelationDTO> materialRelations;

    /**
     * 供应商物料关系DTO
     */
    @Data
    public static class SupplierMaterialRelationDTO implements Serializable {
        private static final long serialVersionUID = 1L;

        private Long id;
        private Long materialId;
        private String materialName;
        private String materialCode;
        private BigDecimal supplyPrice;
        private Integer deliveryDays;
        private Integer isDefault;
        private Integer status;
    }
}
