package com.erp.common.utils;

import com.erp.common.redis.RedisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * 业务单号生成器（基于Redis实现）
 * <p>提供统一的业务单号生成规则，格式：前缀 + 日期(yyyyMMdd) + 序列号</p>
 * <p>支持多实例部署，通过Redis原子操作保证全局唯一性</p>
 *
 * @author ERP Team
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BusinessNoGenerator {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");
    /**
     * Redis key前缀
     */
    private static final String REDIS_KEY_PREFIX = "biz:no:";
    /**
     * 序列号过期时间（天），保留2天防止跨天边界问题
     */
    private static final long SEQUENCE_EXPIRE_DAYS = 2;

    private final RedisService redisService;

    /**
     * 生成采购申请单号
     * 格式：PA + yyyyMMdd + 4位序列号
     * 示例：PA202604110001
     *
     * @return 采购申请单号
     */
    public String generatePurchaseApplyNo() {
        return generateBusinessNoWithRedis("PA");
    }

    /**
     * 生成采购订单号
     * 格式：PO + yyyyMMdd + 4位序列号
     * 示例：PO202604110001
     *
     * @return 采购订单号
     */
    public String generatePurchaseOrderNo() {
        return generateBusinessNoWithRedis("PO");
    }

    /**
     * 生成采购入库单号
     * 格式：PI + yyyyMMdd + 4位序列号
     * 示例：PI202604110001
     *
     * @return 采购入库单号
     */
    public String generateStockInNo() {
        return generateBusinessNoWithRedis("PI");
    }

    /**
     * 生成销售报价单号
     * 格式：SQ + yyyyMMdd + 4位序列号
     * 示例：SQ202604110001
     *
     * @return 销售报价单号
     */
    public String generateSaleQuoteNo() {
        return generateBusinessNoWithRedis("SQ");
    }

    /**
     * 生成销售订单号
     * 格式：SO + yyyyMMdd + 4位序列号
     * 示例：SO202604110001
     *
     * @return 销售订单号
     */
    public String generateSaleOrderNo() {
        return generateBusinessNoWithRedis("SO");
    }

    /**
     * 生成销售出库单号
     * 格式：SO + yyyyMMdd + 4位序列号
     * 示例：SO202604110001
     *
     * @return 销售出库单号
     */
    public String generateStockOutNo() {
        return generateBusinessNoWithRedis("SO");
    }

    /**
     * 生成入库单号（库存模块）
     * 格式：IN + yyyyMMdd + 4位序列号
     * 示例：IN202604110001
     *
     * @return 入库单号
     */
    public String generateInboundNo() {
        return generateBusinessNoWithRedis("IN");
    }

    /**
     * 生成出库单号（库存模块）
     * 格式：OUT + yyyyMMdd + 4位序列号
     * 示例：OUT202604110001
     *
     * @return 出库单号
     */
    public String generateOutboundNo() {
        return generateBusinessNoWithRedis("OUT");
    }

    /**
     * 生成收款单号
     * 格式：CR + yyyyMMdd + 4位序列号
     * 示例：CR202605010001
     *
     * @return 收款单号
     */
    public String generateCollectionNo() {
        return generateBusinessNoWithRedis("CR");
    }

    /**
     * 生成付款单号
     * 格式：PAY + yyyyMMdd + 4位序列号
     * 示例：PAY202605020001
     *
     * @return 付款单号
     */
    public String generatePaymentNo() {
        return generateBusinessNoWithRedis("PAY");
    }

    /**
     * 生成应付账款单号
     * 格式：AP + yyyyMMdd + 4位序列号
     * 示例：AP202605020001
     *
     * @return 应付账款单号
     */
    public String generateAccountsPayableNo() {
        return generateBusinessNoWithRedis("AP");
    }

    /**
     * 生成应收账款单号
     * 格式：AR + yyyyMMdd + 4位序列号
     * 示例：AR202605020001
     *
     * @return 应收账款单号
     */
    public String generateAccountsReceivableNo() {
        return generateBusinessNoWithRedis("AR");
    }

    /**
     * 生成调拨单号
     * 格式：TO + yyyyMMdd + 4位序列号
     * 示例：TO202605020001
     *
     * @return 调拨单号
     */
    public String generateTransferOrderNo() {
        return generateBusinessNoWithRedis("TO");
    }

    /**
     * 生成盘点单号
     * 格式：IC + yyyyMMdd + 4位序列号
     * 示例：IC202605020001
     *
     * @return 盘点单号
     */
    public String generateInventoryCheckNo() {
        return generateBusinessNoWithRedis("IC");
    }

    /**
     * 基于Redis生成业务单号（线程安全，支持多实例）
     * 格式：前缀 + yyyyMMdd + 4位序列号（不足补0）
     * <p>使用Redis原子自增操作保证分布式环境下的唯一性</p>
     *
     * @param prefix 业务前缀（PA/PO/SQ/SO/PI/IN/OUT）
     * @return 业务单号
     */
    private String generateBusinessNoWithRedis(String prefix) {
        String dateStr = LocalDate.now().format(DATE_FORMATTER);
        String key = REDIS_KEY_PREFIX + prefix + ":" + dateStr;

        try {
            // Redis原子自增
            Long sequence = redisService.increment(key);

            if (sequence == null) {
                log.error("Redis生成单号失败，sequence为null，key: {}", key);
                throw new IllegalStateException("Redis生成单号失败");
            }

            // 首次创建时设置过期时间（2天，防止跨天边界问题）
            if (sequence == 1) {
                redisService.expire(key, SEQUENCE_EXPIRE_DAYS * 24 * 3600); // 转换为秒
                log.debug("初始化单号序列，key: {}, 过期时间: {}天", key, SEQUENCE_EXPIRE_DAYS);
            }

            // 格式：PA202604110001
            String businessNo = prefix + dateStr + String.format("%04d", sequence);
            log.debug("生成业务单号: {}", businessNo);
            return businessNo;

        } catch (Exception e) {
            log.error("Redis生成单号异常，降级使用UUID方案，prefix: {}", prefix, e);
            // 降级方案：使用前缀 + 时间戳 + UUID后8位
            String fallbackNo = generateBusinessNoWithUUID(prefix);
            log.warn("⚠️ 使用降级单号方案，请检查Redis服务状态！降级单号: {}", fallbackNo);
            return fallbackNo;
        }
    }

    /**
     * 降级方案：基于UUID生成业务单号
     * 当Redis不可用时使用此方法
     * 格式：前缀 + 时间戳 + UUID后8位
     *
     * @param prefix 业务前缀
     * @return 业务单号
     */
    private String generateBusinessNoWithUUID(String prefix) {
        String timestamp = String.valueOf(System.currentTimeMillis());
        String uuidSuffix = UUID.randomUUID().toString().substring(24); // 取后8位
        return prefix + timestamp + uuidSuffix;
    }
}
