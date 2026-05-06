package com.erp.basic.domain.dto.resp;

import lombok.Data;

import java.io.Serializable;

/**
 * 物料信息响应DTO（简化版）
 * 用于批量查询等场景返回简化的物料信息
 *
 * @author ERP Team
 */
@Data
public class MaterialSimpleRespDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 物料ID
     */
    private Long id;

    /**
     * 物料名称
     */
    private String materialName;

    /**
     * 物料编码
     */
    private String materialCode;

    /**
     * 规格
     */
    private String spec;

    /**
     * 单位
     */
    private String unit;
}