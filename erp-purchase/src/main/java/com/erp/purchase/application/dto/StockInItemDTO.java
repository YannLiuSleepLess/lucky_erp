package com.erp.purchase.application.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 采购入库单项数据传输对象
 * 用于分页查询返回的采购入库单列表项
 *
 * @author ERP Team
 */
@Data
public class StockInItemDTO implements Serializable {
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
     * 入库单状态：1-待确认，2-已确认，3-已完成，4-已取消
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
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
