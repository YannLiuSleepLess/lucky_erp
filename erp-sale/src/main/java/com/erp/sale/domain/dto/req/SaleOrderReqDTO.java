package com.erp.sale.domain.dto.req;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 销售订单请求DTO
 * <p>用于接收创建或更新销售订单的请求数据</p>
 *
 * @author ERP Team
 */
@Data
public class SaleOrderReqDTO {
    /**
     * 订单ID（更新时必填）
     */
    private Long id;

    /**
     * 订单编号
     */
    private String orderNo;

    /**
     * 销售日期
     */
    private LocalDateTime saleDate;

    /**
     * 客户ID
     */
    private Long customerId;

    /**
     * 客户名称（冗余字段）
     */
    private String customerName;

    /**
     * 备注
     */
    private String remark;

    /**
     * 订单项列表
     */
    private List<SaleOrderItemReqDTO> items;
}
