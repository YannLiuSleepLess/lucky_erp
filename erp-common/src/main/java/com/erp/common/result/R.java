package com.erp.common.result;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 统一响应结果封装类
 * 用于标准化API接口的返回格式
 * <p>
 * 主要功能：
 * - 封装响应状态码（code）
 * - 封装响应消息（msg）
 * - 封装响应数据（data）
 * - 自动生成时间戳和请求ID
 *
 * @param <T> 响应数据类型
 * @author ERP Team
 */
@Data
public class R<T> {

    /**
     * 响应状态码
     * 200-成功，其他-失败
     */
    private int code;

    /**
     * 响应消息
     */
    private String msg;

    /**
     * 响应数据
     */
    private T data;

    /**
     * 响应时间戳
     */
    private LocalDateTime timestamp;

    /**
     * 请求ID
     * 用于全链路追踪
     */
    private String requestId;

    /**
     * 私有构造函数
     * 自动初始化时间戳和请求ID
     */
    private R() {
        this.timestamp = LocalDateTime.now();
        this.requestId = UUID.randomUUID().toString();
    }

    /**
     * 创建成功响应（带数据）
     *
     * @param data 响应数据
     * @param <T>  数据类型
     * @return 成功响应对象
     */
    public static <T> R<T> ok(T data) {
        R<T> r = new R<>();
        r.setCode(200);
        r.setMsg("success");
        r.setData(data);
        return r;
    }

    /**
     * 创建成功响应（无数据）
     *
     * @param <T> 数据类型
     * @return 成功响应对象
     */
    public static <T> R<T> ok() {
        return ok(null);
    }

    /**
     * 创建失败响应
     *
     * @param code 错误码
     * @param msg  错误信息
     * @param <T>  数据类型
     * @return 失败响应对象
     */
    public static <T> R<T> failed(int code, String msg) {
        R<T> r = new R<>();
        r.setCode(code);
        r.setMsg(msg);
        return r;
    }

    /**
     * 创建失败响应（使用默认错误码500）
     *
     * @param msg 错误信息
     * @param <T> 数据类型
     * @return 失败响应对象
     */
    public static <T> R<T> failed(String msg) {
        return failed(500, msg);
    }
}
