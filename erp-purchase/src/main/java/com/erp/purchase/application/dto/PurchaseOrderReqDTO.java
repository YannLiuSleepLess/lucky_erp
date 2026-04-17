package com.erp.purchase.application.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class PurchaseOrderReqDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String orderNo;
    private LocalDateTime purchaseDate;
    private Long supplierId;

    /**
     * 供应商名称（冗余字段）
     */
    private String supplierName;
    private Integer status;
    private BigDecimal totalAmount;
    private String remark;
    private Long sourceApplyId;  // 来源申请单ID(手动创建时为null)
    private List<PurchaseOrderItemReqDTO> items;
}
