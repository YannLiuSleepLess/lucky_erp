package com.erp.common.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

/**
 * Knife4j OpenAPI 自动配置类
 * 配置全局 API 文档信息、JWT 认证支持
 *
 * @author ERP Team
 */
@Configuration
@ConditionalOnProperty(prefix = "springdoc", name = "enabled", havingValue = "true", matchIfMissing = true)
public class Knife4jAutoConfiguration {

    @Value("${spring.application.name:erp-service}")
    private String applicationName;

    @Value("${server.port:8080}")
    private String serverPort;

    /**
     * 配置 OpenAPI 全局信息
     * 包含 JWT Bearer Token 认证支持
     *
     * @return OpenAPI 配置对象
     */
    @Bean
    public OpenAPI customOpenAPI() {
        // 配置 JWT Bearer Token 安全方案
        SecurityScheme securityScheme = new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT")
                .name("Authorization")
                .in(SecurityScheme.In.HEADER)
                .description("请输入 JWT Token，格式：Bearer {token}");

        // 全局添加 JWT 认证要求
        SecurityRequirement securityRequirement = new SecurityRequirement().addList("JWT");

        // 配置服务器信息（动态获取当前服务地址）
        List<Server> servers = new ArrayList<>();
        Server server = new Server()
                .url("http://localhost:" + serverPort)
                .description("本地开发环境");
        servers.add(server);

        return new OpenAPI()
                .info(new Info()
                        .title(formatTitle(applicationName))
                        .version("1.0.0")
                        .description("ERP 系统 API 接口文档 - " + formatTitle(applicationName))
                        .contact(new Contact()
                                .name("ERP Team")
                                .email("support@erp.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0.html")))
                .servers(servers)
                .schemaRequirement("JWT", securityScheme)
                .addSecurityItem(securityRequirement);
    }

    /**
     * 格式化应用标题
     *
     * @param appName 应用名称
     * @return 格式化后的标题
     */
    private String formatTitle(String appName) {
        if (appName == null || appName.isEmpty()) {
            return "ERP Service";
        }
        // 将 erp-auth-center 转换为 Erp Auth Center
        String[] parts = appName.split("-");
        StringBuilder title = new StringBuilder();
        for (String part : parts) {
            if (!part.isEmpty()) {
                title.append(Character.toUpperCase(part.charAt(0)))
                        .append(part.substring(1))
                        .append(" ");
            }
        }
        return title.toString().trim();
    }
}
