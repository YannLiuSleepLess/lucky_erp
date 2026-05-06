package com.erp.purchase.domain.entity.valueobject;

import lombok.Value;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 采购订单明细信息值对象
 * <p>封装采购订单明细的核心信息，包括物料ID、数量、单价等</p>
 *
 * @author ERP Team
 */
@Value
public class OrderItemInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 物料ID
     */
    Long materialId;

    /**
     * 数量
     */
    BigDecimal quantity;

    /**
     * 单价
     */
    BigDecimal unitPrice;

    /**
     * 小计金额
     */
    BigDecimal subtotal;


}
