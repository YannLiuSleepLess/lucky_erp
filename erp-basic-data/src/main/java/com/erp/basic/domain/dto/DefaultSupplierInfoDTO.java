package com.erp.basic.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 默认供应信息DTO
 * <p>包含物料的默认供应商ID、名称和供应价格</p>
 *
 * @author ERP Team
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DefaultSupplierInfoDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 物料ID
     */
    private Long materialId;

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 供应商名称
     */
    private String supplierName;

    /**
     * 供应价格
     */
    private BigDecimal supplyPrice;
}
