package com.erp.purchase.domain.entity.valueobject;

import lombok.Value;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 采购入库单明细信息值对象
 * <p>封装采购入库单明细的核心信息，包括物料ID、入库数量、单价等</p>
 *
 * @author ERP Team
 */
@Value
public class StockInItemInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 物料ID
     */
    Long materialId;

    /**
     * 入库数量
     */
    BigDecimal stockInQuantity;

    /**
     * 单价
     */
    BigDecimal unitPrice;

    /**
     * 小计金额
     */
    BigDecimal subtotal;

    /**
     * 批次号
     */
    String batchNo;


}
