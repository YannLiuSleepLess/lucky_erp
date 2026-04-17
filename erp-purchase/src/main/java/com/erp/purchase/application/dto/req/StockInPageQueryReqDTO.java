package com.erp.purchase.application.dto.req;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

import java.io.Serializable;

/**
 * 采购入库单分页查询请求DTO
 * 用于接收采购入库单分页查询的请求参数，支持多条件组合查询
 *
 * @author ERP Team
 */
@Data
public class StockInPageQueryReqDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 入库单号（模糊查询）
     */
    private String stockInNo;

    /**
     * 供应商ID（精确匹配）
     */
    private Long supplierId;

    /**
     * 采购订单ID（精确匹配）
     */
    private Long purchaseOrderId;

    /**
     * 仓库ID（精确匹配）
     */
    private Long warehouseId;

    /**
     * 入库单状态（精确匹配）：1-待确认，2-已确认，3-已完成，4-已取消
     */
    private Integer status;

    /**
     * 当前页码，从1开始
     */
    @Min(value = 1, message = "页码必须大于等于1")
    private Integer pageNum = 1;

    /**
     * 每页大小
     */
    @Min(value = 1, message = "每页大小必须大于等于1")
    @Max(value = 100, message = "每页大小不能超过100")
    private Integer pageSize = 10;

    /**
     * 排序字段（默认按创建时间排序）
     */
    private String orderBy = "createTime";

    /**
     * 排序方向：ASC-升序，DESC-降序（默认降序）
     */
    private String orderDirection = "DESC";
}
