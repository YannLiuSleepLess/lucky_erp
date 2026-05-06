package com.erp.common.constant;

/**
 * 时间相关常量
 * <p>定义系统中常用的时间计算常量，避免魔法值</p>
 *
 * @author ERP Team
 */
public final class TimeConstant {

    /**
     * 1天的毫秒数
     */
    public static final long MILLIS_PER_DAY = 24L * 60 * 60 * 1000;
    /**
     * 1小时的毫秒数
     */
    public static final long MILLIS_PER_HOUR = 60L * 60 * 1000;
    /**
     * 1分钟的毫秒数
     */
    public static final long MILLIS_PER_MINUTE = 60L * 1000;
    /**
     * 1秒的毫秒数
     */
    public static final long MILLIS_PER_SECOND = 1000L;
    /**
     * 30天的毫秒数（常用于到期日期计算）
     */
    public static final long MILLIS_30_DAYS = 30L * MILLIS_PER_DAY;
    /**
     * 7天的毫秒数
     */
    public static final long MILLIS_7_DAYS = 7L * MILLIS_PER_DAY;
    /**
     * 60天的毫秒数
     */
    public static final long MILLIS_60_DAYS = 60L * MILLIS_PER_DAY;
    /**
     * 90天的毫秒数
     */
    public static final long MILLIS_90_DAYS = 90L * MILLIS_PER_DAY;

    private TimeConstant() {
    }
}
