package com.erp.inventory.domain.entity.valueobject;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.Value;

import java.io.Serializable;
import java.time.LocalDateTime;

@Value
@Builder
@AllArgsConstructor
@NoArgsConstructor(force = true, access = lombok.AccessLevel.PRIVATE)
public class TransferInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    String transferNo;
    LocalDateTime transferDate;
    Long sourceWarehouseId;
    Long targetWarehouseId;
    String sourceWarehouseName;
    String targetWarehouseName;
    Integer status;
    String remark;
}
