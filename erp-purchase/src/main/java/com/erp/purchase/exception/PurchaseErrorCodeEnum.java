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
     * 采购订单号已存在
     */
    PURCHASE_ORDER_NO_DUPLICATE(6001, "采购订单号已存在"),
    /**
     * 采购订单明细不能为空
     */
    PURCHASE_ORDER_ITEMS_REQUIRED(6002, "采购订单明细不能为空"),
    /**
     * 手动创建订单必须指定供应商
     */
    PURCHASE_ORDER_SUPPLIER_REQUIRED(6003, "手动创建订单必须指定供应商"),
    /**
     * 物料-供应商关系无效
     */
    MATERIAL_SUPPLIER_INVALID(6004, "物料-供应商关系无效"),
    /**
     * 采购订单已审核，不允许修改
     */
    PURCHASE_ORDER_ALREADY_AUDITED(6005, "采购订单已审核，不允许修改"),
    /**
     * 采购订单ID不能为空
     */
    PURCHASE_ORDER_ID_REQUIRED(6006, "采购订单ID不能为空"),
    /**
     * 采购订单不存在
     */
    PURCHASE_ORDER_NOT_FOUND(6007, "采购订单不存在"),

    /**
     * 采购申请ID不能为空
     */
    PURCHASE_APPLY_ID_REQUIRED(7001, "采购申请ID不能为空"),
    /**
     * 采购申请不存在
     */
    PURCHASE_APPLY_NOT_FOUND(7002, "采购申请不存在"),
    /**
     * 采购申请状态不允许转订单
     */
    PURCHASE_APPLY_STATUS_INVALID_FOR_CONVERT(7003, "采购申请状态不允许转订单"),
    /**
     * 采购申请单号重复
     */
    PURCHASE_APPLY_NO_DUPLICATE(7004, "采购申请单号已存在"),
    /**
     * 采购申请明细不能为空
     */
    PURCHASE_APPLY_ITEMS_REQUIRED(7005, "采购申请明细不能为空"),
    /**
     * 采购申请已审核，不允许修改
     */
    PURCHASE_APPLY_ALREADY_AUDITED(7006, "采购申请已审核，不允许修改"),
    /**
     * 入库单ID不能为空
     */
    STOCK_IN_ID_REQUIRED(8001, "入库单ID不能为空"),
    /**
     * 入库单不存在
     */
    STOCK_IN_NOT_FOUND(8002, "入库单不存在"),
    /**
     * 入库单明细不能为空
     */
    STOCK_IN_ITEMS_REQUIRED(8003, "入库单明细不能为空"),
    /**
     * 入库单已确认，不允许修改
     */
    STOCK_IN_ALREADY_CONFIRMED(8004, "入库单已确认，不允许修改");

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
