package com.erp.common.exception;

import lombok.Getter;

/**
 * 通用错误码枚举
 * 定义系统级别的通用错误码
 *
 * @author ERP Team
 */
@Getter
public enum ErrorCodeEnum implements IErrorCode {
    /**
     * 成功
     */
    SUCCESS(200, "成功"),

    // ==================== 1xxx: 通用错误 ====================
    /**
     * 系统错误
     */
    SYSTEM_ERROR(1000, "系统错误"),
    /**
     * 参数校验失败
     */
    VALIDATION_ERROR(1001, "参数校验失败"),
    /**
     * 业务异常
     */
    BUSINESS_ERROR(1002, "业务异常"),
    /**
     * 数据序列化失败
     */
    SERIALIZATION_ERROR(1003, "数据序列化失败"),

    // ==================== 2xxx: 认证授权 ====================
    /**
     * 未登录或Token失效
     */
    UNAUTHORIZED(2000, "未登录或Token失效"),
    /**
     * 权限不足
     */
    FORBIDDEN(2001, "权限不足"),
    /**
     * Token过期
     */
    TOKEN_EXPIRED(2002, "Token已过期"),

    // ==================== 3xxx: 数据操作 ====================
    /**
     * 数据不存在
     */
    DATA_NOT_FOUND(3000, "数据不存在"),
    /**
     * 数据重复
     */
    DATA_DUPLICATE(3001, "数据已存在"),
    /**
     * 数据库操作失败
     */
    DATABASE_ERROR(3002, "数据库操作失败"),

    // ==================== 4xxx: 外部依赖(MQ/Redis/API) ====================
    /**
     * 消息队列发送失败
     */
    MQ_SEND_ERROR(4000, "消息队列发送失败"),
    /**
     * 消息队列消费失败
     */
    MQ_CONSUME_ERROR(4001, "消息队列消费失败"),
    /**
     * MQ消息格式错误
     */
    MQ_MESSAGE_FORMAT_ERROR(4002, "MQ消息格式错误"),
    /**
     * MQ消息字段类型错误
     */
    MQ_MESSAGE_FIELD_TYPE_ERROR(4003, "MQ消息字段类型错误"),
    /**
     * Redis操作失败
     */
    REDIS_ERROR(4004, "Redis操作失败"),
    /**
     * 第三方API调用失败
     */
    EXTERNAL_API_ERROR(4005, "第三方接口调用失败");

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
    ErrorCodeEnum(int code, String message) {
        this.code = code;
        this.message = message;
    }
}