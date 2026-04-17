package com.erp.purchase.application.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 采购入库单响应DTO
 * <p>用于返回采购入库单的响应数据</p>
 *
 * @author ERP Team
 */
@Data
public class StockInRespDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String stockInNo;
    private LocalDateTime stockInDate;
    private Long supplierId;
    private String supplierName;
    private Long purchaseOrderId;
    private String purchaseOrderNo;
    private Long warehouseId;
    private String warehouseName;
    private Integer status;
    private BigDecimal totalAmount;
    private String remark;
    private LocalDateTime createTime;
    private Long createdBy;
    private List<StockInItemRespDTO> items;
}
