package com.erp.purchase.exception;

import com.erp.common.exception.IErrorCode;
import lombok.Getter;

/**
 * 采购模块错误码枚举
 * 定义采购管理相关的错误码和错误信息
 *
 * @author ERP Team
 */
@Getter
public enum PurchaseErrorCodeEnum implements IErrorCode {
    /**
     * 参数错误
     */
    PARAMETER_ERROR(1001, "参数错误"),
    /**
     * 资源不存在
     */
    RESOURCE_NOT_FOUND(1002, "资源不存在"),

    /**
     * 采购订单ID不能为空
     */
    PURCHASE_ORDER_ID_REQUIRED(6001, "采购订单ID不能为空"),
    /**
     * 采购订单不存在
     */
    PURCHASE_ORDER_NOT_FOUND(6002, "采购订单不存在"),

    /**
     * 采购申请ID不能为空
     */
    PURCHASE_APPLY_ID_REQUIRED(7001, "采购申请ID不能为空"),
    /**
     * 采购申请不存在
     */
    PURCHASE_APPLY_NOT_FOUND(7002, "采购申请不存在"),
    /**
     * 采购申请单号重复
     */
    PURCHASE_APPLY_NO_DUPLICATE(7003, "采购申请单号已存在"),
    /**
     * 采购申请明细不能为空
     */
    PURCHASE_APPLY_ITEMS_REQUIRED(7004, "采购申请明细不能为空"),
    /**
     * 采购申请已审核，不允许修改
     */
    PURCHASE_APPLY_ALREADY_AUDITED(7005, "采购申请已审核，不允许修改");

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
    PurchaseErrorCodeEnum(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
