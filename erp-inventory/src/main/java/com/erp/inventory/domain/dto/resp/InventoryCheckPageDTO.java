package com.erp.inventory.domain.dto.resp;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 盘点单分页查询响应DTO
 * 用于列表展示，包含统计信息
 *
 * @author ERP Team
 */
@Data
public class InventoryCheckPageDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String checkNo;
    private LocalDateTime checkDate;
    private Long warehouseId;
    private String warehouseName;
    private Integer status;
    private String remark;
    private LocalDateTime createTime;

    /**
     * 盘点物料数（明细项总数）
     */
    private Integer totalItemCount;

    /**
     * 盘盈物料数（diffQuantity > 0的物料种类数）
     */
    private Integer profitItemCount;

    /**
     * 盘亏物料数（diffQuantity < 0的物料种类数）
     */
    private Integer lossItemCount;
}
