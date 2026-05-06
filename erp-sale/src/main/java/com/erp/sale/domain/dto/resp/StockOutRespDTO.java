package com.erp.sale.domain.dto.resp;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 销售出库单响应DTO
 * <p>用于返回销售出库单的查询结果数据</p>
 *
 * @author ERP Team
 */
@Data
public class StockOutRespDTO {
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
     * 出库项列表
     */
    private List<StockOutItemRespDTO> items;
}
