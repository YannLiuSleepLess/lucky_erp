package com.erp.inventory.domain.dto;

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
    private String saleOrderNo;  // 销售订单编号（冗余字段）
    private Long warehouseId;
    private String warehouseName;  // 仓库名称（冗余字段）
    private Integer status;
    private String remark;
    private LocalDateTime createTime;
    private Long createdBy;
    private List<OutboundOrderItemRespDTO> items;
}
