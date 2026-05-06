package com.erp.inventory.domain.entity.valueobject;

import lombok.Value;

import java.io.Serializable;
import java.math.BigDecimal;

@Value
public class TransferItemInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    Long materialId;
    BigDecimal transferQuantity;
    String batchNo;
    String locationNo;
}
