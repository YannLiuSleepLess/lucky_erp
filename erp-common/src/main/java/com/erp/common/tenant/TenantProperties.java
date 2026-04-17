package com.erp.common.tenant;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 租户配置属性
 * 从配置文件中读取租户相关配置
 * <p>
 * 配置前缀：erp.tenant
 *
 * @author ERP Team
 */
@Data
@Slf4j
@Component
@ConfigurationProperties(prefix = "erp.tenant")
public class TenantProperties {

    /**
     * 需要忽略多租户的表名列表
     * 这些表不会自动添加租户ID过滤条件
     */
    private List<String> ignoreTables = new ArrayList<>();

    /**
     * 需要忽略的表名模式列表
     * 支持通配符匹配，例如：sys_* 表示所有以sys_开头的表
     */
    private List<String> ignoreTablePatterns = new ArrayList<>(); // 支持通配符匹配

    /**
     * 租户ID列名
     * 数据库中存储租户ID的字段名
     */
    private String tenantIdColumn = "tenant_id";

    /**
     * 配置加载完成后打印忽略表列表
     */
    public void setIgnoreTables(List<String> ignoreTables) {
        this.ignoreTables = ignoreTables;
        log.info("多租户忽略表配置: {}", ignoreTables);
    }

    /**
     * 配置加载完成后打印忽略表模式列表
     */
    public void setIgnoreTablePatterns(List<String> ignoreTablePatterns) {
        this.ignoreTablePatterns = ignoreTablePatterns;
        log.info("多租户忽略表模式配置: {}", ignoreTablePatterns);
    }

    /**
     * 判断表是否应该被忽略
     * 如果表在忽略列表中或匹配忽略模式，则不进行租户隔离
     *
     * @param tableName 表名（可能带引号，如 "user"）
     * @return true-忽略，false-不忽略
     */
    public boolean shouldIgnoreTable(String tableName) {
        // 去除表名的引号（PostgreSQL 中保留字需要加引号，如 "user"）
        String cleanTableName = tableName;
        if (tableName != null && tableName.startsWith("\"") && tableName.endsWith("\"")) {
            cleanTableName = tableName.substring(1, tableName.length() - 1);
            log.debug("表名 {} 去除引号后为 {}", tableName, cleanTableName);
        }

        // 精确匹配
        if (ignoreTables.contains(cleanTableName)) {
            log.debug("表 {} 在忽略列表中，跳过租户拦截", cleanTableName);
            return true;
        }

        // 通配符匹配
        for (String pattern : ignoreTablePatterns) {
            if (matchesPattern(cleanTableName, pattern)) {
                log.debug("表 {} 匹配忽略模式 {}，跳过租户拦截", cleanTableName, pattern);
                return true;
            }
        }

        log.debug("表 {} 需要进行租户隔离", cleanTableName);
        return false;
    }

    /**
     * 简单的通配符匹配（支持 * ）
     *
     * @param tableName 表名
     * @param pattern   匹配模式
     * @return true-匹配，false-不匹配
     */
    private boolean matchesPattern(String tableName, String pattern) {
        if (pattern.contains("*")) {
            String regex = pattern.replace("*", ".*");
            return tableName.matches(regex);
        }
        return tableName.equals(pattern);
    }
}
