package com.erp.basic.domain.entity.valueobject;

import lombok.Value;

import java.io.Serializable;

@Value
public class CustomerInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    String customerName;
    String customerCode;
    String industry;
    String settlementMethod;
    String reconciliationCycle;
    String contactPerson;
    String contactPhone;
    String address;
    String remark;
    String creditRating;
    String unifiedSocialCreditCode;


}
