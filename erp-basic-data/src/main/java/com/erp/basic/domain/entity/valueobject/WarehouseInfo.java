package com.erp.basic.domain.entity.valueobject;

import lombok.Value;

import java.io.Serializable;
import java.math.BigDecimal;

@Value
public class WarehouseInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    String warehouseName;
    String warehouseCode;
    String region;
    String address;
    String manager;
    String contactPhone;
    BigDecimal storageCapacity;
    Integer allowNegativeInventory;


}
