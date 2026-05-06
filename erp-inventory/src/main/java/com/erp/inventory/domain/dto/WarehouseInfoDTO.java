package com.erp.inventory.domain.dto;

import lombok.Data;

@Data
public class WarehouseInfoDTO {
    /**
     * 仓库信息DTO（简化版，仅包含库存列表需要的字段）
     */
    private Long id;
    private String warehouseName;
    private String warehouseCode;
}
