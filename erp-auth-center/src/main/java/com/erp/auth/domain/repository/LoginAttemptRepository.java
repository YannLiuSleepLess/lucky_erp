package com.erp.auth.domain.repository;

/**
 * 登录尝试仓储接口
 * 管理登录失败计数和防刷逻辑
 *
 * @author ERP Team
 */
public interface LoginAttemptRepository {

    /**
     * 获取登录失败次数
     *
     * @param account 账号
     * @return 失败次数（不存在返回 0）
     */
    int getFailCount(String account);

    /**
     * 记录登录失败
     *
     * @param account     账号
     * @param lockSeconds 锁定时间（秒）
     */
    void recordFail(String account, long lockSeconds);

    /**
     * 清除登录失败计数
     *
     * @param account 账号
     */
    void clearFailCount(String account);
}
