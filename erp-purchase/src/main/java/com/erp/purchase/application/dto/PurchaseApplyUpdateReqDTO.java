package com.erp.purchase.application.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 采购申请更新请求DTO
 * <p>用于接收更新采购申请的请求数据，不包含不可修改的字段</p>
 *
 * @author ERP Team
 */
@Data
public class PurchaseApplyUpdateReqDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID（必填）
     */
    @NotNull(message = "采购申请ID不能为空")
    private Long id;

    /**
     * 申请人（可选）
     */
    private String applicant;

    /**
     * 申请人姓名（冗余字段，可选）
     */
    private String applicantName;

    /**
     * 备注（可选）
     */
    private String remark;

    /**
     * 申请明细列表（必填）
     */
    @Valid
    @NotEmpty(message = "申请明细不能为空")
    private List<PurchaseApplyItemUpdateReqDTO> items;
}
