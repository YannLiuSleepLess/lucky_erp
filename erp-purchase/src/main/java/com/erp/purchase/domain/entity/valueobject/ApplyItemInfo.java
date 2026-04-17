package com.erp.purchase.domain.entity.valueobject;

import lombok.Getter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * 采购申请明细信息值对象
 * <p>封装采购申请明细的核心信息，包括物料ID、申请数量等</p>
 *
 * @author ERP Team
 */
@Getter
public final class ApplyItemInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 物料ID
     */
    private final Long materialId;

    /**
     * 申请数量
     */
    private final BigDecimal applyQuantity;

    /**
     * 用途说明
     */
    private final String purpose;

    /**
     * 构造方法
     *
     * @param materialId    物料ID
     * @param applyQuantity 申请数量
     * @param purpose       用途说明
     */
    public ApplyItemInfo(Long materialId, BigDecimal applyQuantity, String purpose) {
        this.materialId = materialId;
        this.applyQuantity = applyQuantity;
        this.purpose = purpose;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ApplyItemInfo that = (ApplyItemInfo) o;
        return Objects.equals(materialId, that.materialId) &&
                Objects.equals(applyQuantity, that.applyQuantity) &&
                Objects.equals(purpose, that.purpose);
    }

    @Override
    public int hashCode() {
        return Objects.hash(materialId, applyQuantity, purpose);
    }
}
