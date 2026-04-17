package com.erp.basic.domain.entity.valueobject;

import lombok.Getter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

@Getter
public final class MaterialInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String materialName;
    private final String materialCode;
    private final String spec;
    private final String unit;
    private final BigDecimal price;
    private final String category;
    private final String brand;
    private final BigDecimal purchaseReferencePrice;
    private final BigDecimal saleReferencePrice;
    private final String remark;

    public MaterialInfo(String materialName, String materialCode, String spec, String unit, BigDecimal price,
                        String category, String brand, BigDecimal purchaseReferencePrice,
                        BigDecimal saleReferencePrice, String remark) {
        this.materialName = materialName;
        this.materialCode = materialCode;
        this.spec = spec;
        this.unit = unit;
        this.price = price;
        this.category = category;
        this.brand = brand;
        this.purchaseReferencePrice = purchaseReferencePrice;
        this.saleReferencePrice = saleReferencePrice;
        this.remark = remark;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MaterialInfo that = (MaterialInfo) o;
        return Objects.equals(materialName, that.materialName) &&
                Objects.equals(materialCode, that.materialCode) &&
                Objects.equals(spec, that.spec) &&
                Objects.equals(unit, that.unit) &&
                Objects.equals(price, that.price) &&
                Objects.equals(category, that.category) &&
                Objects.equals(brand, that.brand) &&
                Objects.equals(purchaseReferencePrice, that.purchaseReferencePrice) &&
                Objects.equals(saleReferencePrice, that.saleReferencePrice) &&
                Objects.equals(remark, that.remark);
    }

    @Override
    public int hashCode() {
        return Objects.hash(materialName, materialCode, spec, unit, price, category, brand,
                purchaseReferencePrice, saleReferencePrice, remark);
    }
}
