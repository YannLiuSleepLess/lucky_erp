package com.erp.purchase.domain.entity.valueobject;

import lombok.Value;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 采购申请信息值对象
 * <p>封装采购申请的核心信息，包括申请单号、申请日期、申请人等</p>
 *
 * @author ERP Team
 */
@Value
public class ApplyInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 申请单号
     */
    String applyNo;

    /**
     * 申请日期
     */
    LocalDateTime applyDate;

    /**
     * 申请人
     */
    String applicant;

    /**
     * 申请人姓名（冗余字段）
     */
    String applicantName;

    /**
     * 审核状态
     */
    Integer auditStatus;

    /**
     * 总金额
     */
    BigDecimal totalAmount;

    /**
     * 备注
     */
    String remark;


}
