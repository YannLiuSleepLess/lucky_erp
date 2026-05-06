package com.erp.sale.domain.dto.req;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 销售出库单请求DTO
 * <p>用于接收创建或更新销售出库单的请求数据</p>
 *
 * @author ERP Team
 */
@Data
public class StockOutReqDTO {
    /**
     * 出库单ID（更新时必填）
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
     * 客户名称（冗余字段）
     */
    private String customerName;

    /**
     * 销售订单ID
     */
    private Long saleOrderId;

    /**
     * 销售订单编号（冗余字段）
     */
    private String orderNo;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 仓库名称（冗余字段）
     */
    private String warehouseName;

    /**
     * 备注
     */
    private String remark;

    /**
     * 出库项列表
     */
    private List<StockOutItemReqDTO> items;
}
