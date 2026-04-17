package com.erp.purchase.application.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 采购申请创建请求DTO
 * <p>用于接收创建采购申请的请求数据，不包含后端自动生成的字段</p>
 *
 * @author ERP Team
 */
@Data
public class PurchaseApplyCreateReqDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 申请人（必填）
     */
    @NotBlank(message = "申请人不能为空")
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
    private List<PurchaseApplyItemCreateReqDTO> items;
}
