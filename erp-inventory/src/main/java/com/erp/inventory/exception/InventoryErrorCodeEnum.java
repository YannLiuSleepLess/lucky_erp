package com.erp.inventory.exception;

import com.erp.common.exception.IErrorCode;
import lombok.Getter;

/**
 * 库存模块错误码枚举
 * 定义库存管理相关的错误码和错误信息
 *
 * @author ERP Team
 */
@Getter
public enum InventoryErrorCodeEnum implements IErrorCode {
    /**
     * 参数错误
     */
    PARAMETER_ERROR(1001, "参数错误"),
    /**
     * 资源不存在
     */
    RESOURCE_NOT_FOUND(1002, "资源不存在"),

    /**
     * 库存ID不能为空
     */
    INVENTORY_ID_REQUIRED(8001, "库存ID不能为空"),
    /**
     * 库存不存在
     */
    INVENTORY_NOT_FOUND(8002, "库存不存在"),
    /**
     * 库存不足
     */
    INVENTORY_INSUFFICIENT(8003, "库存不足"),

    /**
     * 入库单ID不能为空
     */
    INBOUND_ORDER_ID_REQUIRED(8101, "入库单ID不能为空"),
    /**
     * 入库单不存在
     */
    INBOUND_ORDER_NOT_FOUND(8102, "入库单不存在"),

    /**
     * 出库单ID不能为空
     */
    OUTBOUND_ORDER_ID_REQUIRED(8201, "出库单ID不能为空"),
    /**
     * 出库单不存在
     */
    OUTBOUND_ORDER_NOT_FOUND(8202, "出库单不存在"),

    /**
     * 调拨单ID不能为空
     */
    TRANSFER_ORDER_ID_REQUIRED(8301, "调拨单ID不能为空"),
    /**
     * 调拨单不存在
     */
    TRANSFER_ORDER_NOT_FOUND(8302, "调拨单不存在"),

    /**
     * 盘点单ID不能为空
     */
    INVENTORY_CHECK_ID_REQUIRED(8401, "盘点单ID不能为空"),
    /**
     * 盘点单不存在
     */
    INVENTORY_CHECK_NOT_FOUND(8402, "盘点单不存在");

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
    InventoryErrorCodeEnum(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
