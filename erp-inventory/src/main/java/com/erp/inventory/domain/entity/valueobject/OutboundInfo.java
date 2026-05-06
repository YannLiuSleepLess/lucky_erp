package com.erp.inventory.domain.entity.valueobject;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.Value;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Value
@Builder
@AllArgsConstructor
@NoArgsConstructor(force = true, access = lombok.AccessLevel.PRIVATE)
public class OutboundInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    String outboundNo;
    LocalDateTime outboundDate;
    Long saleOrderId;
    String saleOrderNo;  // 销售订单编号（冗余字段）
    Long warehouseId;
    String warehouseName;  // 仓库名称（冗余字段）
    BigDecimal totalAmount;
    Integer status;
    String remark;
}
