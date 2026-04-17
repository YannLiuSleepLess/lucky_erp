package com.erp.basic.application.dto.resp;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 供应商分页响应DTO
 * 用于返回供应商分页查询的结果数据
 *
 * @author ERP Team
 */
@Data
public class SupplierPageRespDTO implements Serializable {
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
     * 供应商列表数据
     */
    private List<SupplierItemDTO> list;

    /**
     * 供应商项DTO
     */
    @Data
    public static class SupplierItemDTO implements Serializable {
        private static final long serialVersionUID = 1L;

        /**
         * 供应商ID
         */
        private Long id;

        /**
         * 供应商名称
         */
        private String supplierName;

        /**
         * 供应商编码
         */
        private String supplierCode;

        /**
         * 主营类别
         */
        private String mainCategory;

        /**
         * 结算方式
         */
        private String settlementMethod;

        /**
         * 供货周期
         */
        private String supplyCycle;

        /**
         * 纳税人类型
         */
        private String taxpayerType;

        /**
         * 联系人
         */
        private String contactPerson;

        /**
         * 联系电话
         */
        private String contactPhone;

        /**
         * 地址
         */
        private String address;

        /**
         * 信用等级
         */
        private String creditRating;

        /**
         * 统一社会信用代码
         */
        private String unifiedSocialCreditCode;

        /**
         * 状态：0-禁用，1-启用
         */
        private Integer status;

        /**
         * 创建时间
         */
        private LocalDateTime createTime;
    }
}
