package com.erp.basic.application.dto;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 客户项数据传输对象
 * 用于分页查询返回的客户列表项
 *
 * @author ERP Team
 */
@Data
public class CustomerItemDTO implements Serializable {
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
