package com.erp.auth;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * 认证中心启动类
 * ERP系统认证授权服务的入口点
 *
 * @author ERP Team
 */
@SpringBootApplication(scanBasePackages = {"com.erp.auth", "com.erp.common"})
@EnableDiscoveryClient
@MapperScan({"com.erp.auth.infrastructure.mapper", "com.erp.common.mq"})
public class AuthCenterApplication {
    /**
     * 应用启动入口方法
     *
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(AuthCenterApplication.class, args);
    }
}
