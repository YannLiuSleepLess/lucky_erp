package com.erp.sale.domain.entity.valueobject;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 销售出库单信息值对象
 * <p>封装销售出库单的核心业务属性，确保领域模型的完整性</p>
 *
 * @author ERP Team
 */
@Data
@Builder
@AllArgsConstructor
public class StockOutInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 出库单编号
     */
    String stockOutNo;

    /**
     * 出库日期
     */
    LocalDateTime stockOutDate;

    /**
     * 客户ID
     */
    Long customerId;

    /**
     * 客户名称（冗余字段）
     */
    String customerName;

    /**
     * 销售订单ID
     */
    Long saleOrderId;

    /**
     * 销售订单编号（冗余字段）
     */
    String orderNo;

    /**
     * 仓库ID
     */
    Long warehouseId;

    /**
     * 仓库名称（冗余字段）
     */
    String warehouseName;

    /**
     * 出库单状态
     */
    Integer status;

    /**
     * 出库总金额
     */
    BigDecimal totalAmount;

    /**
     * 备注
     */
    String remark;
}
