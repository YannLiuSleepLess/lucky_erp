package com.erp.auth.application.dto.req;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

/**
 * 部门分页查询请求DTO
 * 用于接收部门分页查询的请求参数，支持按部门名称模糊查询（包含子部门）
 *
 * @author ERP Team
 */
@Data
public class DeptPageQueryReqDTO {
    /**
     * 部门名称（模糊查询，同时查询部门名称及其父部门名称）
     */
    private String deptName;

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
