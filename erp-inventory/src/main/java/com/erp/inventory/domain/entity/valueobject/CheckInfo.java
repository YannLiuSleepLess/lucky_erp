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
public class CheckInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    String checkNo;
    LocalDateTime checkDate;
    Long warehouseId;
    String warehouseName;
    Integer status;
    String remark;
}
