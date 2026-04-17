package com.erp.finance.application.dto.resp;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * 付款记录分页响应项DTO
 * <p>用于返回付款记录分页查询的结果数据项，包含应付账款相关信息</p>
 *
 * @author ERP System
 * @since 1.0
 */
@Data
public class PaymentRecordItemDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 付款编号
     */
    private String paymentNo;

    /**
     * 付款日期
     */
    private Date paymentDate;

    /**
     * 付款金额
     */
    private BigDecimal paymentAmount;

    /**
     * 付款方式
     */
    private String paymentMethod;

    /**
     * 备注
     */
    private String remark;

    /**
     * 应付账款ID
     */
    private Long accountsPayableId;

    /**
     * 应付账款编号
     */
    private String payableNo;

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 供应商名称
     */
    private String supplierName;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
