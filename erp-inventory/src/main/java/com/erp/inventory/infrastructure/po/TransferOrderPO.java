package com.erp.inventory.infrastructure.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.erp.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 调拨单表
 * 对应数据库表：transfer_order
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("transfer_order")
public class TransferOrderPO extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 调拨编号
     */
    @TableField("transfer_no")
    private String transferNo;

    /**
     * 调拨日期
     */
    @TableField("transfer_date")
    private LocalDateTime transferDate;

    /**
     * 源仓库ID
     */
    @TableField("source_warehouse_id")
    private Long sourceWarehouseId;

    /**
     * 目标仓库ID
     */
    @TableField("target_warehouse_id")
    private Long targetWarehouseId;

    /**
     * 源仓库名称（冗余字段）
     */
    @TableField("source_warehouse_name")
    private String sourceWarehouseName;

    /**
     * 目标仓库名称（冗余字段）
     */
    @TableField("target_warehouse_name")
    private String targetWarehouseName;

    /**
     * 状态（1：待确认，2：已完成，3：已取消）
     */
    @TableField("status")
    private Integer status;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;
}
