package com.erp.inventory.domain.dto.resp;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 调拨单项数据传输对象
 * 用于分页查询返回的调拨单列表项
 *
 * @author ERP Team
 */
@Data
public class TransferOrderItemDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 调拨单ID
     */
    private Long id;

    /**
     * 调拨单号
     */
    private String transferNo;

    /**
     * 调拨日期
     */
    private LocalDateTime transferDate;

    /**
     * 源仓库ID
     */
    private Long sourceWarehouseId;

    /**
     * 源仓库名称（冗余字段）
     */
    private String sourceWarehouseName;

    /**
     * 目标仓库ID
     */
    private Long targetWarehouseId;

    /**
     * 目标仓库名称（冗余字段）
     */
    private String targetWarehouseName;

    /**
     * 状态：1-待确认，2-已完成，3-已取消
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;
}
