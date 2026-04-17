package com.erp.purchase.application.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 采购申请明细创建请求DTO
 * <p>用于接收创建采购申请明细的请求数据，不包含后端自动生成的字段</p>
 *
 * @author ERP Team
 */
@Data
public class PurchaseApplyItemCreateReqDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 物料ID（必填）
     */
    @NotNull(message = "物料ID不能为空")
    private Long materialId;

    /**
     * 申请数量（必填）
     */
    @NotNull(message = "申请数量不能为空")
    private BigDecimal applyQuantity;

    /**
     * 用途说明（可选）
     */
    private String purpose;
}
