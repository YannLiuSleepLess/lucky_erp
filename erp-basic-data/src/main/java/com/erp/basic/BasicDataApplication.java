package com.erp.basic;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication(scanBasePackages = {"com.erp.basic", "com.erp.common"})
@EnableDiscoveryClient
@MapperScan({"com.erp.basic.infrastructure.mapper", "com.erp.common.mq"})
public class BasicDataApplication {
    public static void main(String[] args) {
        SpringApplication.run(BasicDataApplication.class, args);
    }
}
