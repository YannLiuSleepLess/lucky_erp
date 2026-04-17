package com.erp.basic.application.dto.req;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * 解除物料供应商关系请求DTO
 * 用于接收解除物料与供应商绑定关系的请求参数
 *
 * @author ERP Team
 */
@Data
public class UnbindSupplierRelationReqDTO implements Serializable {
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
}
