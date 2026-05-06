package com.erp.inventory.domain.dto.resp;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 库存查询响应DTO
 * 包含物料和仓库的冗余信息
 *
 * @author ERP Team
 */
@Data
public class InventoryQueryRespDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 库存ID
     */
    private Long id;

    /**
     * 物料ID
     */
    private Long materialId;

    /**
     * 物料编码（冗余字段）
     */
    private String materialCode;

    /**
     * 物料名称（冗余字段）
     */
    private String materialName;

    /**
     * 规格
     */
    private String spec;

    /**
     * 单位
     */
    private String unit;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 仓库编码（冗余字段）
     */
    private String warehouseCode;

    /**
     * 仓库名称（冗余字段）
     */
    private String warehouseName;

    /**
     * 当前库存数量
     */
    private BigDecimal currentQuantity;

    /**
     * 安全库存
     */
    private BigDecimal safetyStock;

    /**
     * 库存状态：1-库存不足，2-库存正常，3-库存充足
     */
    private Integer stockStatus;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 库位号
     */
    private String locationNo;
}
