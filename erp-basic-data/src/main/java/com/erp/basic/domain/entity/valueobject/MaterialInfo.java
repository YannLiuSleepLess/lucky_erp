package com.erp.basic.domain.entity.valueobject;

import lombok.Value;

import java.io.Serializable;
import java.math.BigDecimal;

@Value
public class MaterialInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    String materialName;
    String materialCode;
    String spec;
    String unit;
    BigDecimal price;
    String category;
    String brand;
    BigDecimal purchaseReferencePrice;
    BigDecimal saleReferencePrice;
    String remark;


}
