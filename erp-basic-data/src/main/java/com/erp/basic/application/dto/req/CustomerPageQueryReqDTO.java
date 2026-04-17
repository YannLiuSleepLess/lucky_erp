package com.erp.basic.application.dto.req;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

import java.io.Serializable;

/**
 * 客户分页查询请求DTO
 * 用于接收客户分页查询的请求参数，支持多条件组合查询
 *
 * @author ERP Team
 */
@Data
public class CustomerPageQueryReqDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 客户名称（模糊查询）
     */
    private String customerName;

    /**
     * 客户编码（模糊查询）
     */
    private String customerCode;

    /**
     * 信用等级（精确匹配）
     */
    private String creditRating;

    /**
     * 状态（精确匹配）：1-启用，2-禁用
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
