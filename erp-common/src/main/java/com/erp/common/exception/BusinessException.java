package com.erp.common.exception;

import lombok.Getter;

/**
 * 业务异常类
 * 用于封装业务逻辑中的异常情况，包含错误码和错误信息
 * <p>
 * 使用场景：
 * - 参数校验失败
 * - 业务规则违反
 * - 资源不存在等可预期的业务异常
 *
 * @author ERP Team
 */
@Getter
public class BusinessException extends RuntimeException {

    /**
     * 错误码
     */
    private final int code;

    /**
     * 错误信息
     */
    private final String msg;

    /**
     * 构造函数
     *
     * @param code 错误码
     * @param msg  错误信息
     */
    public BusinessException(int code, String msg) {
        super(msg);
        this.code = code;
        this.msg = msg;
    }

    /**
     * 构造函数（使用默认业务错误码）
     *
     * @param msg 错误信息
     */
    public BusinessException(String msg) {
        this(ErrorCodeEnum.BUSINESS_ERROR.getCode(), msg);
    }

    /**
     * 构造函数（使用错误码接口）
     *
     * @param errorCode 错误码接口实现
     */
    public BusinessException(IErrorCode errorCode) {
        this(errorCode.getCode(), errorCode.getMessage());
    }
}