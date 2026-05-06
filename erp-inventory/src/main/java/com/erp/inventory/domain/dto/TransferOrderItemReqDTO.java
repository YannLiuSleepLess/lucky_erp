package com.erp.inventory.domain.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class TransferOrderItemReqDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id; // 更新时使用，创建时为null
    private Long materialId;
    private BigDecimal transferQuantity;
}
