package com.erp.inventory.application.dto;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class InboundOrderRespDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long tenantId;
    private String inboundNo;
    private LocalDateTime inboundDate;
    private Long purchaseOrderId;
    private String purchaseOrderNo;
    private Long warehouseId;
    private String warehouseName;
    private Integer status;
    private String remark;
    private LocalDateTime createTime;
    private Long createdBy;
    private List<InboundOrderItemRespDTO> items;
}
