package com.erp.purchase.application.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 采购入库单明细响应DTO
 * <p>用于返回采购入库单明细的响应数据</p>
 *
 * @author ERP Team
 */
@Data
public class StockInItemRespDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long stockInId;
    private Long materialId;
    private String materialCode;      // 物料编码
    private String materialName;      // 物料名称
    private String specification;     // 规格
    private String unit;              // 单位
    private BigDecimal stockInQuantity;
    private BigDecimal unitPrice;
    private BigDecimal subtotal;
    private String batchNo;
    private LocalDateTime createTime;
}
