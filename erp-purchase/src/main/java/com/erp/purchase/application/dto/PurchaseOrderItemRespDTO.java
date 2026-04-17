package com.erp.purchase.application.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class PurchaseOrderItemRespDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long purchaseOrderId;
    private Long materialId;

    /**
     * 物料编码（冗余字段）
     */
    private String materialCode;

    /**
     * 物料名称（冗余字段）
     */
    private String materialName;

    /**
     * 规格型号（冗余字段）
     */
    private String specification;

    /**
     * 单位（冗余字段）
     */
    private String unit;

    private BigDecimal quantity;
    private BigDecimal unitPrice;
    private BigDecimal subtotal;
    private LocalDateTime createTime;
}
