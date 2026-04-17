package com.erp.inventory.application.dto.resp;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 入库单项数据传输对象
 * 用于分页查询返回的入库单列表项
 *
 * @author ERP Team
 */
@Data
public class InboundOrderItemDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 入库单ID
     */
    private Long id;

    /**
     * 入库单号
     */
    private String inboundNo;

    /**
     * 入库日期
     */
    private LocalDateTime inboundDate;

    /**
     * 采购订单ID
     */
    private Long purchaseOrderId;

    /**
     * 采购订单编号（冗余字段）
     */
    private String purchaseOrderNo;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 入库仓库名称（冗余字段）
     */
    private String warehouseName;

    /**
     * 总金额
     */
    private BigDecimal totalAmount;

    /**
     * 状态：1-待确认，2-已完成，3-已取消
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
