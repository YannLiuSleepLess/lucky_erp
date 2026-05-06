package com.erp.sale.domain.dto.resp;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 销售订单项响应DTO
 * <p>用于返回销售订单项的查询结果数据</p>
 *
 * @author ERP Team
 */
@Data
public class SaleOrderItemRespDTO {
    /**
     * 订单项ID
     */
    private Long id;

    /**
     * 物料ID
     */
    private Long materialId;

    /**
     * 物料编号
     */
    private String materialCode;

    /**
     * 物料名称
     */
    private String materialName;

    /**
     * 规格型号
     */
    private String specification;

    /**
     * 单位
     */
    private String unit;

    /**
     * 数量
     */
    private BigDecimal quantity;

    /**
     * 单价
     */
    private BigDecimal unitPrice;

    /**
     * 小计金额
     */
    private BigDecimal subtotal;
}
