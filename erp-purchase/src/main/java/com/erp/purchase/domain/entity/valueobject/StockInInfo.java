package com.erp.purchase.domain.entity.valueobject;

import lombok.Value;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 采购入库单信息值对象
 * <p>封装采购入库单的核心信息，包括入库单号、入库日期、供应商等</p>
 *
 * @author ERP Team
 */
@Value
public class StockInInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 入库单号
     */
    String stockInNo;

    /**
     * 入库日期
     */
    LocalDateTime stockInDate;

    /**
     * 供应商ID
     */
    Long supplierId;

    /**
     * 供应商名称（冗余字段）
     */
    String supplierName;

    /**
     * 采购订单ID
     */
    Long purchaseOrderId;

    /**
     * 采购订单编号（冗余字段）
     */
    String purchaseOrderNo;

    /**
     * 仓库ID
     */
    Long warehouseId;

    /**
     * 入库仓库名称（冗余字段）
     */
    String warehouseName;

    /**
     * 入库单状态
     */
    Integer status;

    /**
     * 总金额
     */
    BigDecimal totalAmount;

    /**
     * 备注
     */
    String remark;


}
