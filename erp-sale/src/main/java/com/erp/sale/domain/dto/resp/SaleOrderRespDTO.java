package com.erp.sale.domain.dto.resp;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 销售订单响应DTO
 * <p>用于返回销售订单的查询结果数据</p>
 *
 * @author ERP Team
 */
@Data
public class SaleOrderRespDTO {
    /**
     * 订单ID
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
     * 订单总金额
     */
    private BigDecimal totalAmount;

    /**
     * 订单状态
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;

    /**
     * 订单项列表
     */
    private List<SaleOrderItemRespDTO> items;
}
