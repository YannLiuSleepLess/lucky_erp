package com.erp.purchase.application.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 采购申请明细更新请求DTO
 * <p>用于接收更新采购申请明细的请求数据，不包含后端管理的字段</p>
 *
 * @author ERP Team
 */
@Data
public class PurchaseApplyItemUpdateReqDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 明细ID（可选，新增明细时为空）
     */
    private Long id;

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
