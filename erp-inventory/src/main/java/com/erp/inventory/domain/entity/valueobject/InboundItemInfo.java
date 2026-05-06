package com.erp.inventory.domain.entity.valueobject;

import lombok.Value;

import java.io.Serializable;
import java.math.BigDecimal;

@Value
public class InboundItemInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    Long materialId;
    BigDecimal inboundQuantity;
    BigDecimal actualUnitPrice;
    BigDecimal subtotal;
    String batchNo;
    String locationNo;
}
