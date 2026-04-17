package com.erp.common.exception;

/**
 * 错误码接口
 * 所有模块的错误码枚举都应实现此接口
 *
 * @author ERP Team
 */
public interface IErrorCode {
    /**
     * 获取错误码
     *
     * @return 错误码
     */
    int getCode();

    /**
     * 获取错误信息
     *
     * @return 错误信息
     */
    String getMessage();
}
