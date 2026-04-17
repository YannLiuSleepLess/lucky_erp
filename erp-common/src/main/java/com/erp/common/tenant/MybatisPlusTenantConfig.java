package com.erp.common.tenant;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.handler.TenantLineHandler;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.TenantLineInnerInterceptor;
import lombok.RequiredArgsConstructor;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.LongValue;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis Plus多租户配置
 * 自动为SQL语句添加租户ID过滤条件，实现数据隔离
 * <p>
 * 主要功能：
 * - 配置多租户拦截器，自动在SQL中添加WHERE tenant_id = ?
 * - 配置分页插件，支持不同数据库的分页语法
 * - 根据驱动类型自动识别数据库类型
 *
 * @author ERP Team
 */
@Configuration
@RequiredArgsConstructor
public class MybatisPlusTenantConfig {

    private final TenantProperties tenantProperties;

    @Value("${spring.datasource.driver-class-name:org.postgresql.Driver}")
    private String driverClassName;

    /**
     * 配置MyBatis Plus拦截器
     * 包含多租户拦截器和分页拦截器
     *
     * @return MyBatis Plus拦截器
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();

        // 添加多租户拦截器
        TenantLineInnerInterceptor tenantInterceptor = new TenantLineInnerInterceptor(new TenantLineHandler() {
            @Override
            public Expression getTenantId() {
                Long tenantId = TenantContextHolder.getTenantId();
                return tenantId != null ? new LongValue(tenantId) : null;
            }

            @Override
            public String getTenantIdColumn() {
                return tenantProperties.getTenantIdColumn();
            }

            @Override
            public boolean ignoreTable(String tableName) {
                return tenantProperties.shouldIgnoreTable(tableName);
            }
        });
        interceptor.addInnerInterceptor(tenantInterceptor);

        // 根据驱动类型自动识别数据库
        DbType dbType = detectDbType(driverClassName);
        PaginationInnerInterceptor paginationInterceptor = new PaginationInnerInterceptor(dbType);
        paginationInterceptor.setMaxLimit(1000L);
        interceptor.addInnerInterceptor(paginationInterceptor);

        return interceptor;
    }

    /**
     * 根据驱动类名检测数据库类型
     *
     * @param driverClassName 驱动类名
     * @return 数据库类型枚举
     */
    private DbType detectDbType(String driverClassName) {
        if (driverClassName == null) {
            return DbType.POSTGRE_SQL; // 默认
        }

        String lowerDriver = driverClassName.toLowerCase();
        if (lowerDriver.contains("mysql")) {
            return DbType.MYSQL;
        } else if (lowerDriver.contains("postgresql") || lowerDriver.contains("postgres")) {
            return DbType.POSTGRE_SQL;
        } else if (lowerDriver.contains("oracle")) {
            return DbType.ORACLE;
        } else if (lowerDriver.contains("sqlserver") || lowerDriver.contains("mssql")) {
            return DbType.SQL_SERVER;
        } else if (lowerDriver.contains("h2")) {
            return DbType.H2;
        } else {
            // 默认使用PostgreSQL
            return DbType.POSTGRE_SQL;
        }
    }
}
