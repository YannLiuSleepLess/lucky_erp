package com.erp.sale.application.dto.req;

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
     * 备注
     */
    private String remark;

    /**
     * 出库项列表
     */
    private List<StockOutItemReqDTO> items;
}
