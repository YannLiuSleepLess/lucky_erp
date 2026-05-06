package com.erp.purchase.infrastructure.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.erp.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 采购申请表
 * 对应数据库表：purchase_apply
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("purchase_apply")
public class PurchaseApplyPO extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 申请编号
     */
    @TableField("apply_no")
    private String applyNo;

    /**
     * 申请日期
     */
    @TableField("apply_date")
    private LocalDateTime applyDate;

    /**
     * 申请人
     */
    @TableField("applicant")
    private String applicant;

    /**
     * 申请人姓名（冗余字段）
     */
    @TableField("applicant_name")
    private String applicantName;

    /**
     * 审核状态（1：待审核，2：已审核，3：已拒绝）
     */
    @TableField("audit_status")
    private Integer auditStatus;

    /**
     * 执行状态（1：未开始，2：处理中，3：全部完成，4：部分拒绝，5：全部拒绝）
     */
    @TableField("execution_status")
    private Integer executionStatus;

    /**
     * 总金额
     */
    @TableField("total_amount")
    private BigDecimal totalAmount;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;
}
