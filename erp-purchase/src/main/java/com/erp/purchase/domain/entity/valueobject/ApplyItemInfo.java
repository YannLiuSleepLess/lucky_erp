package com.erp.purchase.domain.entity.valueobject;

import lombok.Value;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 采购申请明细信息值对象
 * <p>封装采购申请明细的核心信息，包括物料ID、申请数量等</p>
 *
 * @author ERP Team
 */
@Value
public class ApplyItemInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 物料ID
     */
    Long materialId;

    /**
     * 申请数量
     */
    BigDecimal applyQuantity;

    /**
     * 用途说明
     */
    String purpose;


}
