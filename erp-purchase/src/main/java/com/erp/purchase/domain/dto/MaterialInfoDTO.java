package com.erp.purchase.domain.dto;

import lombok.Data;

/**
 * 物料信息DTO
 * <p>用于跨服务传输物料基本信息</p>
 *
 * @author ERP Team
 */
@Data
public class MaterialInfoDTO {
    /**
     * 物料ID
     */
    private Long id;

    /**
     * 物料名称
     */
    private String materialName;

    /**
     * 物料编码
     */
    private String materialCode;

    /**
     * 规格
     */
    private String spec;

    /**
     * 单位
     */
    private String unit;

    public MaterialInfoDTO() {
    }

    public MaterialInfoDTO(Long id, String materialName, String materialCode, String spec, String unit) {
        this.id = id;
        this.materialName = materialName;
        this.materialCode = materialCode;
        this.spec = spec;
        this.unit = unit;
    }
}
