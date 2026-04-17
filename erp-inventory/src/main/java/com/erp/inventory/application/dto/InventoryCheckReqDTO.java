package com.erp.inventory.application.dto;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class InventoryCheckReqDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long tenantId;
    private String checkNo;
    private LocalDateTime checkDate;
    private Long warehouseId;
    private Integer status;
    private String remark;
    private List<InventoryCheckItemReqDTO> items;
}
