package com.erp.inventory.application.dto;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OutboundOrderRespDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long tenantId;
    private String outboundNo;
    private LocalDateTime outboundDate;
    private Long saleOrderId;
    private Long warehouseId;
    private Integer status;
    private String remark;
    private LocalDateTime createTime;
    private Long createdBy;
    private List<OutboundOrderItemRespDTO> items;
}
