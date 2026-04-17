package com.erp.purchase;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 采购模块启动类
 * <p>采购管理微服务的入口，负责启动Spring Boot应用</p>
 *
 * @author ERP Team
 */
@SpringBootApplication(scanBasePackages = {"com.erp.purchase", "com.erp.common"})
@EnableDiscoveryClient
@EnableFeignClients
@MapperScan({"com.erp.purchase.infrastructure.mapper", "com.erp.common.mq"})
public class PurchaseApplication {
    /**
     * 主方法，启动应用
     *
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(PurchaseApplication.class, args);
    }
}
