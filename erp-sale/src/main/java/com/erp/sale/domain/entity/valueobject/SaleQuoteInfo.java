package com.erp.sale.domain.entity.valueobject;

import lombok.Getter;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 销售报价信息值对象
 * <p>封装销售报价的核心业务属性，确保领域模型的完整性</p>
 *
 * @author ERP Team
 */
@Getter
public final class SaleQuoteInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 报价单编号
     */
    private final String quoteNo;

    /**
     * 报价日期
     */
    private final LocalDateTime quoteDate;

    /**
     * 客户ID
     */
    private final Long customerId;

    /**
     * 有效期
     */
    private final LocalDateTime validityPeriod;

    /**
     * 备注
     */
    private final String remark;

    public SaleQuoteInfo(String quoteNo, LocalDateTime quoteDate, Long customerId,
                         LocalDateTime validityPeriod, String remark) {
        this.quoteNo = quoteNo;
        this.quoteDate = quoteDate;
        this.customerId = customerId;
        this.validityPeriod = validityPeriod;
        this.remark = remark;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SaleQuoteInfo that = (SaleQuoteInfo) o;
        return Objects.equals(quoteNo, that.quoteNo) &&
                Objects.equals(quoteDate, that.quoteDate) &&
                Objects.equals(customerId, that.customerId) &&
                Objects.equals(validityPeriod, that.validityPeriod) &&
                Objects.equals(remark, that.remark);
    }

    @Override
    public int hashCode() {
        return Objects.hash(quoteNo, quoteDate, customerId, validityPeriod, remark);
    }
}
