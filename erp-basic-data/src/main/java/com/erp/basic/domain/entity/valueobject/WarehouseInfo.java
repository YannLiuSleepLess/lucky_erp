package com.erp.basic.domain.entity.valueobject;

import lombok.Getter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

@Getter
public final class WarehouseInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String warehouseName;
    private final String warehouseCode;
    private final String region;
    private final String address;
    private final String manager;
    private final String contactPhone;
    private final BigDecimal storageCapacity;
    private final Integer allowNegativeInventory;

    public WarehouseInfo(String warehouseName, String warehouseCode, String region, String address,
                         String manager, String contactPhone, BigDecimal storageCapacity, Integer allowNegativeInventory) {
        this.warehouseName = warehouseName;
        this.warehouseCode = warehouseCode;
        this.region = region;
        this.address = address;
        this.manager = manager;
        this.contactPhone = contactPhone;
        this.storageCapacity = storageCapacity;
        this.allowNegativeInventory = allowNegativeInventory;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        WarehouseInfo that = (WarehouseInfo) o;
        return Objects.equals(warehouseName, that.warehouseName) &&
                Objects.equals(warehouseCode, that.warehouseCode) &&
                Objects.equals(region, that.region) &&
                Objects.equals(address, that.address) &&
                Objects.equals(manager, that.manager) &&
                Objects.equals(contactPhone, that.contactPhone) &&
                Objects.equals(storageCapacity, that.storageCapacity) &&
                Objects.equals(allowNegativeInventory, that.allowNegativeInventory);
    }

    @Override
    public int hashCode() {
        return Objects.hash(warehouseName, warehouseCode, region, address, manager, contactPhone,
                storageCapacity, allowNegativeInventory);
    }
}
