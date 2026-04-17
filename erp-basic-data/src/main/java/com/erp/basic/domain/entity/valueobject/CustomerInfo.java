package com.erp.basic.domain.entity.valueobject;

import lombok.Getter;

import java.io.Serializable;
import java.util.Objects;

@Getter
public final class CustomerInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String customerName;
    private final String customerCode;
    private final String industry;
    private final String settlementMethod;
    private final String reconciliationCycle;
    private final String contactPerson;
    private final String contactPhone;
    private final String address;
    private final String remark;
    private final String creditRating;
    private final String unifiedSocialCreditCode;

    public CustomerInfo(String customerName, String customerCode, String industry, String settlementMethod,
                        String reconciliationCycle, String contactPerson, String contactPhone, String address,
                        String remark, String creditRating, String unifiedSocialCreditCode) {
        this.customerName = customerName;
        this.customerCode = customerCode;
        this.industry = industry;
        this.settlementMethod = settlementMethod;
        this.reconciliationCycle = reconciliationCycle;
        this.contactPerson = contactPerson;
        this.contactPhone = contactPhone;
        this.address = address;
        this.remark = remark;
        this.creditRating = creditRating;
        this.unifiedSocialCreditCode = unifiedSocialCreditCode;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CustomerInfo that = (CustomerInfo) o;
        return Objects.equals(customerName, that.customerName) &&
                Objects.equals(customerCode, that.customerCode) &&
                Objects.equals(industry, that.industry) &&
                Objects.equals(settlementMethod, that.settlementMethod) &&
                Objects.equals(reconciliationCycle, that.reconciliationCycle) &&
                Objects.equals(contactPerson, that.contactPerson) &&
                Objects.equals(contactPhone, that.contactPhone) &&
                Objects.equals(address, that.address) &&
                Objects.equals(remark, that.remark) &&
                Objects.equals(creditRating, that.creditRating) &&
                Objects.equals(unifiedSocialCreditCode, that.unifiedSocialCreditCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(customerName, customerCode, industry, settlementMethod, reconciliationCycle,
                contactPerson, contactPhone, address, remark, creditRating, unifiedSocialCreditCode);
    }
}
