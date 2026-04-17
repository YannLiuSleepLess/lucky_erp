package com.erp.purchase.application.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 采购入库单请求DTO
 * <p>用于接收创建或更新采购入库单的请求数据</p>
 *
 * @author ERP Team
 */
@Data
public class StockInReqDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 入库单号
     */
    private String stockInNo;

    /**
     * 入库日期
     */
    private LocalDateTime stockInDate;

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 供应商名称（冗余字段）
     */
    private String supplierName;

    /**
     * 采购订单ID
     */
    private Long purchaseOrderId;

    /**
     * 采购订单编号（冗余字段）
     */
    private String purchaseOrderNo;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 入库仓库名称（冗余字段）
     */
    private String warehouseName;

    /**
     * 状态
     */
    private Integer status;

    /**
     * 总金额
     */
    private BigDecimal totalAmount;

    /**
     * 备注
     */
    private String remark;

    /**
     * 入库明细列表
     */
    private List<StockInItemReqDTO> items;
}
