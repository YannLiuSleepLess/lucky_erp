package com.erp.basic.domain.entity.valueobject;

import lombok.Value;

import java.io.Serializable;

@Value
public class SupplierInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    String supplierName;
    String supplierCode;
    String mainCategory;
    String settlementMethod;
    String supplyCycle;
    String taxpayerType;
    String contactPerson;
    String contactPhone;
    String address;
    String creditRating;
    String unifiedSocialCreditCode;


}
