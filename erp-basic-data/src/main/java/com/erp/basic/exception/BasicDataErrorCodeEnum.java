package com.erp.basic.exception;

import com.erp.common.exception.IErrorCode;
import lombok.Getter;

/**
 * 基础数据模块错误码枚举
 * 符合阿里巴巴Java开发规范：错误码统一管理和维护
 *
 * @author ERP Team
 */
@Getter
public enum BasicDataErrorCodeEnum implements IErrorCode {
    // ========== 通用错误 ==========
    PARAMETER_ERROR(1001, "参数错误"),
    RESOURCE_NOT_FOUND(1002, "资源不存在"),

    // ========== 客户相关错误 ==========
    CUSTOMER_ID_REQUIRED(2001, "客户ID不能为空"),
    CUSTOMER_NOT_FOUND(2002, "客户不存在"),
    CUSTOMER_ALREADY_ENABLED(2003, "客户已处于启用状态"),
    CUSTOMER_ALREADY_DISABLED(2004, "客户已处于禁用状态"),
    CUSTOMER_INFO_REQUIRED(2005, "客户信息不能为空"),

    // ========== 物料相关错误 ==========
    MATERIAL_ID_REQUIRED(3001, "物料ID不能为空"),
    MATERIAL_NOT_FOUND(3002, "物料不存在"),
    MATERIAL_ALREADY_ENABLED(3003, "物料已处于启用状态"),
    MATERIAL_ALREADY_DISABLED(3004, "物料已处于禁用状态"),
    MATERIAL_INFO_REQUIRED(3005, "物料信息不能为空"),
    MATERIAL_NO_SUPPLIER(3006, "物料必须配置至少一个供应商才能启用"),
    MATERIAL_NO_DEFAULT_SUPPLIER(3007, "物料必须设置默认供应商才能启用"),
    MATERIAL_DEFAULT_SUPPLIER_NOT_AVAILABLE(3008, "默认供应商的供应关系状态必须为'可供应'"),
    MATERIAL_DEFAULT_SUPPLIER_DISABLED(3009, "默认供应商必须处于启用状态"),
    MATERIAL_SUPPLIER_RELATION_NOT_FOUND(3010, "物料供应商关系不存在"),
    MATERIAL_DEFAULT_SUPPLIER_CANNOT_DELETE(3011, "默认供应商不能直接删除，请先指定新的默认供应商"),

    // ========== 供应商相关错误 ==========
    SUPPLIER_ID_REQUIRED(4001, "供应商ID不能为空"),
    SUPPLIER_NOT_FOUND(4002, "供应商不存在"),
    SUPPLIER_ALREADY_ENABLED(4003, "供应商已处于启用状态"),
    SUPPLIER_ALREADY_DISABLED(4004, "供应商已处于禁用状态"),
    SUPPLIER_INFO_REQUIRED(4005, "供应商信息不能为空"),
    SUPPLIER_USED_AS_DEFAULT(4006, "该供应商是物料[%s]的默认供应商，无法禁用"),
    SUPPLIER_RELATION_NOT_AVAILABLE(4007, "只有状态为'可供应'的供应商关系才能设为默认供应商"),

    // ========== 仓库相关错误 ==========
    WAREHOUSE_ID_REQUIRED(5001, "仓库ID不能为空"),
    WAREHOUSE_NOT_FOUND(5002, "仓库不存在"),
    WAREHOUSE_ALREADY_ENABLED(5003, "仓库已处于启用状态"),
    WAREHOUSE_ALREADY_DISABLED(5004, "仓库已处于禁用状态"),
    WAREHOUSE_INFO_REQUIRED(5005, "仓库信息不能为空");

    private final int code;
    private final String message;

    BasicDataErrorCodeEnum(int code, String message) {
        this.code = code;
        this.message = message;
    }
}