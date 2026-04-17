package com.erp.purchase.application.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 采购申请请求DTO
 * <p>用于接收创建或更新采购申请的请求数据</p>
 *
 * @author ERP Team
 */
@Data
public class PurchaseApplyReqDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 申请单号
     */
    private String applyNo;

    /**
     * 申请日期
     */
    private LocalDateTime applyDate;

    /**
     * 申请人
     */
    private String applicant;

    /**
     * 申请人姓名（冗余字段）
     */
    private String applicantName;

    /**
     * 总金额
     */
    private BigDecimal totalAmount;

    /**
     * 审核状态
     */
    private Integer auditStatus;

    /**
     * 备注
     */
    private String remark;

    /**
     * 申请明细列表
     */
    private List<PurchaseApplyItemReqDTO> items;
}
