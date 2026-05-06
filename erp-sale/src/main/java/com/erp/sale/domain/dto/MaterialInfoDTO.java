package com.erp.sale.domain.dto;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class MaterialInfoDTO {

    /**
     * 物料信息DTO（简化版，供其他服务调用）
     */
    private String id;
    private String materialName;
    private String materialCode;
    private String spec;
    private String unit;
}
