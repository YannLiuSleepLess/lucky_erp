package com.erp.sale.exception;

import com.erp.common.exception.IErrorCode;
import lombok.Getter;

/**
 * 销售模块错误码枚举
 * 定义销售管理相关的错误码和错误信息
 *
 * @author ERP Team
 */
@Getter
public enum SaleErrorCodeEnum implements IErrorCode {
    /**
     * 销售报价单ID不能为空
     */
    SALE_QUOTE_ID_REQUIRED(8001, "销售报价单ID不能为空"),
    /**
     * 销售报价单不存在
     */
    SALE_QUOTE_NOT_FOUND(8002, "销售报价单不存在"),
    /**
     * 销售报价单状态不允许取消
     */
    SALE_QUOTE_STATUS_INVALID_FOR_CANCEL(8003, "只有草稿状态的报价单才能取消"),
    /**
     * 销售报价单状态不允许转换
     */
    SALE_QUOTE_STATUS_INVALID_FOR_CONVERT(8004, "只有草稿状态的报价单才能转换为订单"),
    /**
     * 销售报价单状态不允许更新
     */
    SALE_QUOTE_STATUS_INVALID_FOR_UPDATE(8005, "只有草稿状态的报价单才能被修改"),

    /**
     * 销售订单ID不能为空
     */
    SALE_ORDER_ID_REQUIRED(9001, "销售订单ID不能为空"),
    /**
     * 销售订单不存在
     */
    SALE_ORDER_NOT_FOUND(9002, "销售订单不存在"),
    /**
     * 销售订单状态不允许修改
     */
    SALE_ORDER_STATUS_INVALID_FOR_UPDATE(9003, "只有待审核状态的订单才能被修改"),
    /**
     * 销售订单状态不是待审核
     */
    SALE_ORDER_STATUS_NOT_PENDING(9004, "订单状态不是待审核，无法进行审核操作"),

    /**
     * 出库单ID不能为空
     */
    STOCK_OUT_ID_REQUIRED(10001, "出库单ID不能为空"),
    /**
     * 出库单不存在
     */
    STOCK_OUT_NOT_FOUND(10002, "出库单不存在"),
    /**
     * 出库单状态不允许修改
     */
    STOCK_OUT_STATUS_INVALID_FOR_UPDATE(10003, "只有待出库状态的出库单才能被修改");

    /**
     * 错误码
     */
    private final int code;

    /**
     * 错误信息
     */
    private final String message;

    /**
     * 构造函数
     *
     * @param code    错误码
     * @param message 错误信息
     */
    SaleErrorCodeEnum(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
