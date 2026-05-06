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
public class InboundInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    String inboundNo;
    LocalDateTime inboundDate;
    Long purchaseOrderId;
    String purchaseOrderNo;
    Long warehouseId;
    String warehouseName;
    BigDecimal totalAmount;
    Integer status;
    String remark;
}
