package com.erp.inventory.domain.dto;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class TransferOrderReqDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id; // 更新时使用，创建时为null
    private String transferNo; // 创建时后端生成，前端可不传
    private LocalDateTime transferDate;
    private Long sourceWarehouseId;
    private Long targetWarehouseId;
    private String sourceWarehouseName; // 冗余字段，由前端传入
    private String targetWarehouseName; // 冗余字段，由前端传入
    private Integer status; // 创建时后端设置默认值，前端可不传
    private String remark;
    private List<TransferOrderItemReqDTO> items;
}
