package com.erp.basic.application.dto.req;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

import java.io.Serializable;

/**
 * 物料分页查询请求DTO
 * 用于接收物料分页查询的请求参数，支持多条件组合查询
 *
 * @author ERP Team
 */
@Data
public class MaterialPageQueryReqDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 物料名称（模糊查询）
     */
    private String materialName;

    /**
     * 物料编码（模糊查询）
     */
    private String materialCode;

    /**
     * 分类（精确匹配）
     */
    private String category;

    /**
     * 品牌（模糊查询）
     */
    private String brand;

    /**
     * 状态（精确匹配）：0-禁用，1-启用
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
