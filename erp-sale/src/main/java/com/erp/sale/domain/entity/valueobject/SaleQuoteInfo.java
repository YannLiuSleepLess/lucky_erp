package com.erp.sale.domain.entity.valueobject;

import lombok.Value;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 销售报价信息值对象
 * <p>封装销售报价的核心业务属性，确保领域模型的完整性</p>
 *
 * @author ERP Team
 */
@Value
public class SaleQuoteInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 报价单编号
     */
    String quoteNo;

    /**
     * 报价日期
     */
    LocalDateTime quoteDate;

    /**
     * 客户ID
     */
    Long customerId;

    /**
     * 客户名称（冗余字段）
     */
    String customerName;

    /**
     * 报价单状态：0-草稿，1-已转订单，2-已取消
     */
    Integer status;

    /**
     * 有效期
     */
    LocalDateTime validityPeriod;

    /**
     * 备注
     */
    String remark;


}
