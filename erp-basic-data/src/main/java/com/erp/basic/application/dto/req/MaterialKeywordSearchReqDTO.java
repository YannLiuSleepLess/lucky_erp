package com.erp.basic.application.dto.req;

import lombok.Data;

import java.io.Serializable;

/**
 * 物料关键词搜索请求DTO
 * 用于根据关键词在物料名称或物料编码中进行搜索
 *
 * @author ERP Team
 */
@Data
public class MaterialKeywordSearchReqDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 搜索关键词（可选）
     * 为空时返回最新20条物料，有值时在物料名称和物料编码中模糊匹配
     */
    private String keyword;
}
