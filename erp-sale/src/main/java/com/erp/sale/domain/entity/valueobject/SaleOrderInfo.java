package com.erp.sale.domain.entity.valueobject;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 销售订单信息值对象
 * <p>封装销售订单的核心业务属性，确保领域模型的完整性</p>
 *
 * @author ERP Team
 */
@Data
@Builder
@AllArgsConstructor
public class SaleOrderInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 订单编号
     */
    String orderNo;

    /**
     * 销售日期
     */
    LocalDateTime saleDate;

    /**
     * 客户ID
     */
    Long customerId;

    /**
     * 客户名称（冗余字段）
     */
    String customerName;

    /**
     * 订单总金额
     */
    BigDecimal totalAmount;

    /**
     * 订单状态
     */
    Integer status;

    /**
     * 备注
     */
    String remark;


}
