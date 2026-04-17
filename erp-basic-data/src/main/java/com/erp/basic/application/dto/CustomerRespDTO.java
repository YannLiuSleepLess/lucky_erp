package com.erp.basic.application.dto;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class CustomerRespDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long tenantId;
    private String customerName;
    private String customerCode;
    private String industry;
    private String settlementMethod;
    private String reconciliationCycle;
    private String contactPerson;
    private String contactPhone;
    private String address;
    private String remark;
    private String creditRating;
    private String unifiedSocialCreditCode;
    private Integer status;
    private LocalDateTime createTime;
    private Long createdBy;
}
