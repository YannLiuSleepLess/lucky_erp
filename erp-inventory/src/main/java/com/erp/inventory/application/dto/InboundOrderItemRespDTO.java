package com.erp.inventory.application.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class InboundOrderItemRespDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long inboundOrderId;
    private Long materialId;
    private String materialCode; // 物料编码
    private String materialName; // 物料名称
    private String spec; // 规格
    private String unit; // 单位
    private BigDecimal inboundQuantity;
    private BigDecimal actualUnitPrice;
}
