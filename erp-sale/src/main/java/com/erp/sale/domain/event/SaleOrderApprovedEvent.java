package com.erp.sale.domain.event;

import com.erp.common.event.BaseDomainEvent;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * 销售订单审核通过事件
 * <p>销售订单审核通过后发布，通知财务微服务创建应收账款</p>
 *
 * @author ERP Team
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class SaleOrderApprovedEvent extends BaseDomainEvent {

    private static final long serialVersionUID = 1L;

    /**
     * 销售订单ID
     */
    private Long saleOrderId;

    /**
     * 销售订单编号
     */
    private String orderNo;

    /**
     * 客户ID
     */
    private Long customerId;

    /**
     * 客户名称（冗余字段）
     */
    private String customerName;

    /**
     * 订单总金额
     */
    private BigDecimal totalAmount;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 仓库名称（冗余字段）
     */
    private String warehouseName;

    /**
     * 订单明细
     */
    private List<OrderItem> items;

    /**
     * 订单明细项
     */
    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderItem {
        /**
         * 物料ID
         */
        private Long materialId;

        /**
         * 数量
         */
        private BigDecimal quantity;

        /**
         * 单价
         */
        private BigDecimal unitPrice;

        /**
         * 小计金额
         */
        private BigDecimal subtotal;
    }
}
