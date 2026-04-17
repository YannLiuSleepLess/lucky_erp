package com.erp.finance.exception;

import com.erp.common.exception.IErrorCode;
import lombok.Getter;

/**
 * 财务模块错误码枚举
 * 定义财务相关的错误码和错误信息
 *
 * @author ERP Team
 */
@Getter
public enum FinanceErrorCodeEnum implements IErrorCode {

    /**
     * 应收账款不存在
     */
    ACCOUNTS_RECEIVABLE_NOT_FOUND(40001, "应收账款不存在"),

    /**
     * 应付账款不存在
     */
    ACCOUNTS_PAYABLE_NOT_FOUND(40002, "应付账款不存在"),

    /**
     * 收款记录无效
     */
    COLLECTION_RECORD_INVALID(40003, "收款记录无效"),

    /**
     * 付款记录无效
     */
    PAYMENT_RECORD_INVALID(40004, "付款记录无效");

    private final int code;
    private final String message;

    FinanceErrorCodeEnum(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
