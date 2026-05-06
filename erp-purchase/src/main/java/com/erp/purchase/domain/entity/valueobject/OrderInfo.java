package com.erp.purchase.domain.entity.valueobject;

import lombok.Value;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 采购订单信息值对象
 * <p>封装采购订单的核心信息，包括订单号、采购日期、供应商等</p>
 *
 * @author ERP Team
 */
@Value
public class OrderInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 订单号
     */
    String orderNo;

    /**
     * 采购日期
     */
    LocalDateTime purchaseDate;

    /**
     * 供应商ID
     */
    Long supplierId;

    /**
     * 供应商名称（冗余字段）
     */
    String supplierName;

    /**
     * 订单状态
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

    /**
     * 来源申请单ID(手动创建时为null)
     */
    Long sourceApplyId;


}
