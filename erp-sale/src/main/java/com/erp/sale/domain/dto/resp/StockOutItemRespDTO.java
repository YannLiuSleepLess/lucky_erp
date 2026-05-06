package com.erp.sale.domain.dto.resp;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 销售出库单项响应DTO
 * <p>用于返回销售出库项的查询结果数据</p>
 *
 * @author ERP Team
 */
@Data
public class StockOutItemRespDTO {
    /**
     * 出库项ID
     */
    private Long id;

    /**
     * 物料ID
     */
    private Long materialId;

    /**
     * 出库数量
     */
    private BigDecimal stockOutQuantity;

    /**
     * 单价
     */
    private BigDecimal unitPrice;

    /**
     * 小计金额
     */
    private BigDecimal subtotal;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 库位号
     */
    private String locationNo;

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
