package com.erp.inventory.domain.entity.valueobject;

import lombok.Value;

import java.io.Serializable;
import java.math.BigDecimal;

@Value
public class CheckItemInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    Long materialId;
    BigDecimal systemInventoryQuantity;
    BigDecimal actualInventoryQuantity;
    BigDecimal differenceQuantity;
    String differenceReason;
    String batchNo;
    String locationNo;
}
