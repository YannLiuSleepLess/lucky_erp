package com.erp.common.constant;

/**
 * 通用状态常量
 * <p>定义系统中通用的启用/禁用状态，避免各模块重复定义</p>
 * <p>适用场景：租户、客户、供应商、物料、仓库等基础数据的启用/禁用状态</p>
 *
 * @author ERP Team
 */
public final class CommonStatusConstant {

    /**
     * 状态：启用
     * <p>适用于：租户、客户、供应商、物料、仓库等基础数据</p>
     */
    public static final int STATUS_ENABLED = 1;
    /**
     * 状态：禁用
     * <p>适用于：租户、客户、供应商、物料、仓库等基础数据</p>
     */
    public static final int STATUS_DISABLED = 2;

    private CommonStatusConstant() {
    }
}
