package com.erp.inventory.domain.dto;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class InventoryCheckRespDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long tenantId;
    private String checkNo;
    private LocalDateTime checkDate;
    private Long warehouseId;
    private String warehouseName;
    private Integer status;
    private String remark;
    private LocalDateTime createTime;
    private Long createdBy;
    private List<InventoryCheckItemRespDTO> items;

    // 统计数据
    private Integer totalItemCount;    // 盘点物料总数
    private Integer profitItemCount;   // 盘盈物料数
    private Integer lossItemCount;     // 盘亏物料数
}
