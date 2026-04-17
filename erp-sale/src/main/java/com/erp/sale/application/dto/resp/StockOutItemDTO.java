package com.erp.sale.application.dto.resp;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 销售出库分页响应项DTO
 * <p>用于返回销售出库分页查询的列表项数据</p>
 *
 * @author ERP Team
 */
@Data
public class StockOutItemDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 出库单ID
     */
    private Long id;

    /**
     * 出库单编号
     */
    private String stockOutNo;

    /**
     * 出库日期
     */
    private LocalDateTime stockOutDate;

    /**
     * 客户ID
     */
    private Long customerId;

    /**
     * 销售订单ID
     */
    private Long saleOrderId;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 出库单状态
     */
    private Integer status;

    /**
     * 出库总金额
     */
    private BigDecimal totalAmount;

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
