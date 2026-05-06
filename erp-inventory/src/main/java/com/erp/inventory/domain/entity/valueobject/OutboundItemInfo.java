package com.erp.inventory.domain.entity.valueobject;

import lombok.Value;

import java.io.Serializable;
import java.math.BigDecimal;

@Value
public class OutboundItemInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    Long materialId;
    BigDecimal outboundQuantity;
    BigDecimal unitPrice;
    BigDecimal subtotal;
    String batchNo;
    String locationNo;
}
