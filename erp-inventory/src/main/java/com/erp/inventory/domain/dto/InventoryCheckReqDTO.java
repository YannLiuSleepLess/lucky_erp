package com.erp.inventory.domain.dto;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class InventoryCheckReqDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id; // 更新时使用，创建时为null
    private String checkNo; // 创建时后端生成，前端可不传
    private LocalDateTime checkDate;
    private Long warehouseId;
    private String warehouseName; // 冗余字段，由前端传入
    private Integer status; // 创建时后端设置默认值，前端可不传
    private String remark;
    private List<InventoryCheckItemReqDTO> items;
}
