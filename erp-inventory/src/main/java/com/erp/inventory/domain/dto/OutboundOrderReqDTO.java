package com.erp.inventory.domain.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OutboundOrderReqDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id; // 更新时使用，创建时为null
    private String outboundNo; // 创建时后端生成，前端可不传
    private LocalDateTime outboundDate;
    private Long saleOrderId;
    private String saleOrderNo;  // 销售订单编号（冗余字段）
    private Long warehouseId;
    private String warehouseName;  // 仓库名称（冗余字段）
    private BigDecimal totalAmount;  // 总金额
    private Integer status; // 创建时后端设置默认值，前端可不传
    private String remark;
    private List<OutboundOrderItemReqDTO> items;
}
