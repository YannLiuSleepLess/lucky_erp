package com.erp.basic.application.dto.resp;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 客户分页响应DTO
 * 用于返回客户分页查询的结果数据
 *
 * @author ERP Team
 */
@Data
public class CustomerPageRespDTO implements Serializable {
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
     * 客户列表数据
     */
    private List<CustomerItemDTO> list;

    /**
     * 客户项DTO
     */
    @Data
    public static class CustomerItemDTO implements Serializable {
        private static final long serialVersionUID = 1L;

        /**
         * 客户ID
         */
        private Long id;

        /**
         * 客户名称
         */
        private String customerName;

        /**
         * 客户编码
         */
        private String customerCode;

        /**
         * 行业
         */
        private String industry;

        /**
         * 结算方式
         */
        private String settlementMethod;

        /**
         * 对账周期
         */
        private String reconciliationCycle;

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
         * 备注
         */
        private String remark;

        /**
         * 信用等级
         */
        private String creditRating;

        /**
         * 统一社会信用代码
         */
        private String unifiedSocialCreditCode;

        /**
         * 状态：1-启用，2-禁用
         */
        private Integer status;

        /**
         * 创建时间
         */
        private LocalDateTime createTime;
    }
}
