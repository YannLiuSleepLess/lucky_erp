package com.erp.inventory.application.dto.req;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

import java.io.Serializable;

/**
 * 库存分页查询请求DTO
 * 用于接收库存分页查询的请求参数，支持多条件组合查询
 *
 * @author ERP Team
 */
@Data
public class InventoryPageQueryReqDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 物料ID（精确匹配）
     */
    private Long materialId;

    /**
     * 仓库ID（精确匹配）
     */
    private Long warehouseId;

    /**
     * 库存状态（精确匹配）：1-库存不足，2-库存正常，3-库存充足
     */
    private Integer stockStatus;

    /**
     * 批次号（模糊查询）
     */
    private String batchNo;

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
