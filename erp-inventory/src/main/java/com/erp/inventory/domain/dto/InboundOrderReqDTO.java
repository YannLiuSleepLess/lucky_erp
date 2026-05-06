package com.erp.inventory.domain.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class InboundOrderReqDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id; // 更新时使用，创建时为null
    private String inboundNo; // 创建时后端生成，前端可不传
    private LocalDateTime inboundDate;
    private Long purchaseOrderId;
    private String purchaseOrderNo;
    private Long warehouseId;
    private String warehouseName;
    private BigDecimal totalAmount;
    private Integer status; // 创建时后端设置默认值，前端可不传
    private String remark;
    private List<InboundOrderItemReqDTO> items;
}
