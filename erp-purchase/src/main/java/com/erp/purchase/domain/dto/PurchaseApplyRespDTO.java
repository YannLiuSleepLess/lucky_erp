package com.erp.purchase.domain.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class PurchaseApplyRespDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String applyNo;
    private LocalDateTime applyDate;
    private String applicant;
    private String applicantName;
    private BigDecimal totalAmount;
    private Integer auditStatus;
    private Integer executionStatus;
    private String remark;
    private LocalDateTime createTime;
    private Long createdBy;
    private List<PurchaseApplyItemRespDTO> items;
}
