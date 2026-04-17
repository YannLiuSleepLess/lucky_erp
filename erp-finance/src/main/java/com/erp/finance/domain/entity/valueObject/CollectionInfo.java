package com.erp.finance.domain.entity.valueObject;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 收款信息值对象
 * <p>封装收款记录的核心业务数据，包括收款编号、金额、方式等</p>
 *
 * @author ERP System
 * @since 1.0
 */
@Data
public class CollectionInfo {
    /**
     * 收款编号
     */
    private String collectionNo;

    /**
     * 收款日期
     */
    private Date collectionDate;

    /**
     * 收款金额
     */
    private BigDecimal collectionAmount;

    /**
     * 收款方式
     */
    private String collectionMethod;

    /**
     * 备注
     */
    private String remark;

    public CollectionInfo() {
    }

    /**
     * 构造收款信息对象
     *
     * @param collectionNo     收款编号
     * @param collectionDate   收款日期
     * @param collectionAmount 收款金额
     * @param collectionMethod 收款方式
     * @param remark           备注
     */
    public CollectionInfo(String collectionNo, Date collectionDate, BigDecimal collectionAmount, String collectionMethod, String remark) {
        this.collectionNo = collectionNo;
        this.collectionDate = collectionDate;
        this.collectionAmount = collectionAmount;
        this.collectionMethod = collectionMethod;
        this.remark = remark;
    }
}