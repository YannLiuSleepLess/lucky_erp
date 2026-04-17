package com.erp.sale;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 销售模块启动类
 * <p>负责启动销售微服务，启用服务发现和Feign客户端功能</p>
 *
 * @author ERP Team
 */
@SpringBootApplication(scanBasePackages = {"com.erp.sale", "com.erp.common"})
@EnableDiscoveryClient
@EnableFeignClients
@MapperScan({"com.erp.sale.infrastructure.mapper", "com.erp.common.mq"})
public class SaleApplication {
    /**
     * 主启动方法
     *
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(SaleApplication.class, args);
    }
}
