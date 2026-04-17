package com.erp.basic.application.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 绑定物料供应商关系请求DTO
 *
 * @author ERP Team
 */
@Data
public class BindSupplierRelationReqDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 物料ID（必填）
     */
    @NotNull(message = "物料ID不能为空")
    private Long materialId;

    /**
     * 供应商ID（必填）
     */
    @NotNull(message = "供应商ID不能为空")
    private Long supplierId;

    /**
     * 供应价格（必填，代表询价报价后的最终价格）
     */
    @NotNull(message = "供应价格不能为空")
    @DecimalMin(value = "0.01", message = "供应价格必须大于0")
    private BigDecimal supplyPrice;

    /**
     * 交货天数（可选）
     */
    private Integer deliveryDays;

    /**
     * 是否默认供应商（true：是，false：否）
     */
    private Boolean isDefault;

    /**
     * 状态（1：可供应，2：暂停供应，3：停止供应）
     */
    private Integer status;
}
