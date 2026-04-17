package com.erp.finance.application.dto.req;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 付款记录分页查询请求DTO
 * <p>用于接收付款记录分页查询的请求参数，支持多条件组合查询</p>
 *
 * @author ERP System
 * @since 1.0
 */
@Data
public class PaymentRecordPageQueryReqDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 付款单号（模糊查询）
     */
    private String paymentNo;

    /**
     * 供应商ID（精确匹配）
     */
    private Long supplierId;

    /**
     * 付款方式（精确匹配）
     */
    private String paymentMethod;

    /**
     * 付款日期开始时间
     */
    private Date paymentDateStart;

    /**
     * 付款日期结束时间
     */
    private Date paymentDateEnd;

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
