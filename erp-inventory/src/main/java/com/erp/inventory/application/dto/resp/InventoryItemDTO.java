package com.erp.inventory.application.dto.resp;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 库存项数据传输对象
 * 用于分页查询返回的库存列表项
 *
 * @author ERP Team
 */
@Data
public class InventoryItemDTO implements Serializable {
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
     * 物料名称
     */
    private String materialName;

    /**
     * 物料编码
     */
    private String materialCode;

    /**
     * 规格型号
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
     * 仓库名称
     */
    private String warehouseName;

    /**
     * 仓库编码
     */
    private String warehouseCode;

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

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
