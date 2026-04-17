package com.erp.purchase.domain.entity.valueobject;

import lombok.Getter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 采购申请信息值对象
 * <p>封装采购申请的核心信息，包括申请单号、申请日期、申请人等</p>
 *
 * @author ERP Team
 */
@Getter
public final class ApplyInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 申请单号
     */
    private final String applyNo;

    /**
     * 申请日期
     */
    private final LocalDateTime applyDate;

    /**
     * 申请人
     */
    private final String applicant;

    /**
     * 申请人姓名（冗余字段）
     */
    private final String applicantName;

    /**
     * 审核状态
     */
    private final Integer auditStatus;

    /**
     * 总金额
     */
    private final BigDecimal totalAmount;

    /**
     * 备注
     */
    private final String remark;

    /**
     * 构造方法
     *
     * @param applyNo       申请单号
     * @param applyDate     申请日期
     * @param applicant     申请人
     * @param applicantName 申请人姓名
     * @param auditStatus   审核状态
     * @param totalAmount   总金额
     * @param remark        备注
     */
    public ApplyInfo(String applyNo, LocalDateTime applyDate, String applicant, String applicantName, Integer auditStatus, BigDecimal totalAmount, String remark) {
        this.applyNo = applyNo;
        this.applyDate = applyDate;
        this.applicant = applicant;
        this.applicantName = applicantName;
        this.auditStatus = auditStatus;
        this.totalAmount = totalAmount;
        this.remark = remark;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ApplyInfo applyInfo = (ApplyInfo) o;
        return Objects.equals(applyNo, applyInfo.applyNo) &&
                Objects.equals(applyDate, applyInfo.applyDate) &&
                Objects.equals(applicant, applyInfo.applicant) &&
                Objects.equals(applicantName, applyInfo.applicantName) &&
                Objects.equals(auditStatus, applyInfo.auditStatus) &&
                Objects.equals(totalAmount, applyInfo.totalAmount) &&
                Objects.equals(remark, applyInfo.remark);
    }

    @Override
    public int hashCode() {
        return Objects.hash(applyNo, applyDate, applicant, applicantName, auditStatus, totalAmount, remark);
    }
}
