package com.erp.basic.application.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 物料项数据传输对象
 * 用于分页查询返回的物料列表项
 *
 * @author ERP Team
 */
@Data
public class MaterialItemDTO implements Serializable {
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

    /**
     * 单价
     */
    private BigDecimal price;

    /**
     * 分类
     */
    private String category;

    /**
     * 品牌
     */
    private String brand;

    /**
     * 采购参考价
     */
    private BigDecimal purchaseReferencePrice;

    /**
     * 销售参考价
     */
    private BigDecimal saleReferencePrice;

    /**
     * 备注
     */
    private String remark;

    /**
     * 状态
     */
    private Integer status;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
