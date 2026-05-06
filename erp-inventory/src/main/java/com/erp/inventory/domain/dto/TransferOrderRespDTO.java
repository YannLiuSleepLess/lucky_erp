package com.erp.inventory.domain.dto;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class TransferOrderRespDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long tenantId;
    private String transferNo;
    private LocalDateTime transferDate;
    private Long sourceWarehouseId;
    private Long targetWarehouseId;
    private String sourceWarehouseName;
    private String targetWarehouseName;
    private Integer status;
    private String remark;
    private LocalDateTime createTime;
    private Long createdBy;
    private List<TransferOrderItemRespDTO> items;
}
