package com.erp.inventory.domain.dto;

import lombok.Data;

@Data
public class MaterialInfoDTO {
    /**
     * 物料信息DTO
     */
    private Long id;
    private String materialName;
    private String materialCode;
    private String spec;
    private String unit;
}
