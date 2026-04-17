package com.erp.purchase.application.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 采购申请项数据传输对象
 * 用于分页查询返回的采购申请列表项
 *
 * @author ERP Team
 */
@Data
public class PurchaseApplyItemDTO implements Serializable {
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
     * 审核状态：1-待审核，2-已审核，3-已拒绝
     */
    private Integer auditStatus;

    /**
     * 总金额
     */
    private BigDecimal totalAmount;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
