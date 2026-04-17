package com.erp.purchase.application.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class PurchaseApplyItemRespDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long purchaseApplyId;
    private Long materialId;
    private String materialCode;      // 物料编码
    private String materialName;      // 物料名称
    private String specification;     // 规格
    private String unit;              // 单位
    private BigDecimal applyQuantity;
    private String purpose;
    private LocalDateTime createTime;
}
