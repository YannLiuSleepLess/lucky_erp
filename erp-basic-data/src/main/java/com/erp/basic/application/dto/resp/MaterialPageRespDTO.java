package com.erp.basic.application.dto.resp;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 物料分页响应DTO
 * 用于返回物料分页查询的结果数据
 *
 * @author ERP Team
 */
@Data
public class MaterialPageRespDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 总记录数
     */
    private Long total;

    /**
     * 总页数
     */
    private Long pages;

    /**
     * 当前页码
     */
    private Integer pageNum;

    /**
     * 每页大小
     */
    private Integer pageSize;

    /**
     * 物料列表数据
     */
    private List<MaterialItemDTO> list;

    /**
     * 物料项DTO
     */
    @Data
    public static class MaterialItemDTO implements Serializable {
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
}
