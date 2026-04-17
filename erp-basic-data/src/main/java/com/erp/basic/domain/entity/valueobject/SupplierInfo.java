package com.erp.basic.domain.entity.valueobject;

import lombok.Getter;

import java.io.Serializable;
import java.util.Objects;

@Getter
public final class SupplierInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String supplierName;
    private final String supplierCode;
    private final String mainCategory;
    private final String settlementMethod;
    private final String supplyCycle;
    private final String taxpayerType;
    private final String contactPerson;
    private final String contactPhone;
    private final String address;
    private final String creditRating;
    private final String unifiedSocialCreditCode;

    public SupplierInfo(String supplierName, String supplierCode, String mainCategory, String settlementMethod,
                        String supplyCycle, String taxpayerType, String contactPerson, String contactPhone,
                        String address, String creditRating, String unifiedSocialCreditCode) {
        this.supplierName = supplierName;
        this.supplierCode = supplierCode;
        this.mainCategory = mainCategory;
        this.settlementMethod = settlementMethod;
        this.supplyCycle = supplyCycle;
        this.taxpayerType = taxpayerType;
        this.contactPerson = contactPerson;
        this.contactPhone = contactPhone;
        this.address = address;
        this.creditRating = creditRating;
        this.unifiedSocialCreditCode = unifiedSocialCreditCode;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SupplierInfo that = (SupplierInfo) o;
        return Objects.equals(supplierName, that.supplierName) &&
                Objects.equals(supplierCode, that.supplierCode) &&
                Objects.equals(mainCategory, that.mainCategory) &&
                Objects.equals(settlementMethod, that.settlementMethod) &&
                Objects.equals(supplyCycle, that.supplyCycle) &&
                Objects.equals(taxpayerType, that.taxpayerType) &&
                Objects.equals(contactPerson, that.contactPerson) &&
                Objects.equals(contactPhone, that.contactPhone) &&
                Objects.equals(address, that.address) &&
                Objects.equals(creditRating, that.creditRating) &&
                Objects.equals(unifiedSocialCreditCode, that.unifiedSocialCreditCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(supplierName, supplierCode, mainCategory, settlementMethod, supplyCycle,
                taxpayerType, contactPerson, contactPhone, address,
                creditRating, unifiedSocialCreditCode);
    }
}
