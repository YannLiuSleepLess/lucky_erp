package com.erp.inventory.domain.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class OutboundOrderItemRespDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long outboundOrderId;
    private Long materialId;
    private BigDecimal outboundQuantity;

    /**
     * 单价
     */
    private BigDecimal unitPrice;

    /**
     * 小计
     */
    private BigDecimal subtotal;

    /**
     * 物料名称（从基础数据服务获取）
     */
    private String materialName;

    /**
     * 规格（从基础数据服务获取）
     */
    private String spec;

    /**
     * 单位（从基础数据服务获取）
     */
    private String unit;
}
