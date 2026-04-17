# SOLO-ERP Cloud

<div align="center">

**基于 Spring Cloud + DDD 的现代化云原生 ERP 系统**

[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://openjdk.java.net/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-2023-blue.svg)](https://spring.io/projects/spring-cloud)
[![MyBatis-Plus](https://img.shields.io/badge/MyBatis--Plus-3.5-red.svg)](https://baomidou.com/)
[![APISIX](https://img.shields.io/badge/APISIX-3.x-purple.svg)](https://apisix.apache.org/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

</div>

---

## 📖 项目简介

SOLO-ERP Cloud 是一个采用 **领域驱动设计（DDD）** 架构的微服务 ERP 系统，涵盖采购、销售、库存、财务等核心业务模块。项目采用云原生技术栈，实现了多租户隔离、RBAC
权限控制、分布式事务等 enterprise-level 特性。

### ✨ 核心特性

- 🏗️ **DDD 分层架构**：清晰的领域层、应用层、基础设施层划分
- 🔐 **多租户隔离**：基于 APISIX 网关 + MyBatis-Plus 插件的双重隔离机制
- 🛡️ **RBAC 权限体系**：Spring Security + Redis 缓存的高性能权限控制
- 🚀 **云原生部署**：支持 Docker + Kubernetes 容器化部署
- 📊 **链路追踪**：集成 SkyWalking 实现全链路监控
- 🔄 **事件驱动**：基于 RabbitMQ + Outbox 模式的可靠消息传递
- 🎯 **高性能优化**：Redis 缓存、JOIN 查询优化、防穿透/防雪崩设计

---

## 🏛️ 系统架构

### 整体架构图

```
┌─────────────────────────────────────────────────────┐
│                  Frontend (Vue3)                     │
└──────────────────┬──────────────────────────────────┘
                   │ HTTPS
                   ▼
┌─────────────────────────────────────────────────────┐
│              APISIX Gateway (9080)                   │
│  ┌──────────────┐  ┌──────────────────────────┐    │
│  │ JWT Verify   │  │ Tenant ID Conversion     │    │
│  │ (Lua Plugin) │  │ (CustomId → Long PK)     │    │
│  └──────────────┘  └──────────────────────────┘    │
└──┬────────┬────────┬────────┬────────┬─────────────┘
   │        │        │        │        │
   ▼        ▼        ▼        ▼        ▼
┌────────┐┌────────┐┌────────┐┌────────┐┌────────┐
│ Auth   ││Purchase││ Sale   ││Inventory││Finance │
│ Center ││ Service││Service ││ Service ││Service │
│ :8081  ││ :8082  ││ :8083  ││ :8084   ││ :8085  │
└────────┘└────────┘└────────┘└────────┘└────────┘
   │        │        │        │        │
   └────────┴────────┼────────┴────────┘
                     │ Feign Calls
                     ▼
┌─────────────────────────────────────────────────────┐
│          PostgreSQL + Redis + RabbitMQ               │
└─────────────────────────────────────────────────────┘
```

### 技术栈

| 类别         | 技术选型                                |
|------------|-------------------------------------|
| **后端框架**   | Spring Boot 3.2 + Spring Cloud 2023 |
| **服务治理**   | Nacos (注册中心 + 配置中心)                 |
| **API 网关** | Apache APISIX 3.x                   |
| **持久层**    | MyBatis-Plus 3.5 + PostgreSQL       |
| **缓存**     | Redis 7.x (StringRedisTemplate)     |
| **消息队列**   | RabbitMQ 3.x (Outbox 模式)            |
| **链路追踪**   | Apache SkyWalking 9.x               |
| **认证授权**   | Spring Security + JWT (jjwt)        |
| **文档**     | Knife4j (OpenAPI 3)                 |
| **工具库**    | Lombok, MapStruct, Hutool           |

---

## 📂 项目结构

```
erp_backend/
├── erp-common/              # 公共模块（租户上下文、异常处理、日志）
├── erp-auth-center/         # 认证中心（用户、角色、菜单、租户管理）
├── erp-basic-data/          # 基础数据（物料、供应商、客户、仓库）
├── erp-purchase/            # 采购管理（采购申请、订单、入库）
├── erp-sale/                # 销售管理（销售订单、出库）
├── erp-inventory/           # 库存管理（库存查询、盘点、调拨）
├── erp-finance/             # 财务管理（应收应付、对账）
├── apisix/                  # APISIX 网关配置（Lua 插件）
├── skywalking/              # SkyWalking 链路追踪配置
└── docs/                    # 架构设计文档
    ├── 权限认证架构说明.md
    ├── 多租户架构说明.md
    ├── rabbitmq-architecture-design.md
    └── database-design-document.md
```

---

## 🚀 快速开始

### 环境要求

- JDK 17+
- Maven 3.8+
- PostgreSQL 14+
- Redis 7.x
- RabbitMQ 3.12+
- Docker & Docker Compose（可选）

### 本地开发

#### 1. 克隆项目

```bash
git clone https://github.com/your-username/SOLO-ERP_Cloud.git
cd SOLO-ERP_Cloud/erp_backend
```

#### 2. 初始化数据库

```bash
# 创建数据库
psql -U postgres -c "CREATE DATABASE erp_auth_center;"
psql -U postgres -c "CREATE DATABASE erp_purchase;"
# ... 其他数据库

# 执行建表脚本
psql -U postgres -d erp_auth_center -f docs/sql/auth_schema.sql
```

#### 3. 启动中间件

```bash
# 使用 Docker Compose 启动 Nacos、PostgreSQL、Redis、RabbitMQ
docker-compose up -d
```

#### 4. 编译并启动服务

```bash
# 编译公共模块
cd erp-common && mvn clean install

# 启动认证中心
cd ../erp-auth-center && mvn spring-boot:run

# 启动其他微服务...
```

#### 5. 访问 API 文档

- 认证中心：http://localhost:8081/api/auth/doc.html
- 采购服务：http://localhost:8082/api/purchase/doc.html

---

## 🔑 核心功能演示

### 1. 多租户隔离

系统通过 **APISIX 网关层租户 ID 转换** + **后端双重校验** 实现租户隔离：

```yaml
# 前端请求
X-Tenant-Id: TENANT001  # 自定义租户编码

# APISIX 网关转换
X-Tenant-Id: 1          # 数据库主键 ID

# 后端自动添加 WHERE tenant_id = 1
```

### 2. RBAC 权限控制

基于 **Spring Security + Redis 缓存** 的高性能权限验证：

```java
@RestController
@RequestMapping("/api/purchase/orders")
public class PurchaseOrderController {
    
    @PostMapping("/{id}/audit")
    @PreAuthorize("hasRole('PURCHASE_MANAGER')")
    public R<Void> audit(@PathVariable Long id) {
        // 只有采购经理可以审核
    }
}
```

**性能优化**：

- ✅ 首次请求：SQL 联合查询（user + tenant + role）
- ✅ 后续请求：Redis 缓存命中（< 1ms）
- ✅ 防穿透：无效用户缓存 NULL 标记（5min）
- ✅ 防雪崩：随机过期时间（30min + 0~5min）

### 3. 可靠消息传递

采用 **Outbox 模式** 保证消息可靠性：

```java
// 1. 业务操作 + 消息记录在同一事务
@Transactional
public void createPurchaseOrder(OrderDTO dto) {
    orderRepository.save(order);
    outboxRepository.save(event);  // 本地消息表
}

// 2. 定时任务扫描未发送消息
@Scheduled(fixedDelay = 5000)
public void sendPendingEvents() {
    List<Event> events = outboxRepository.findPending();
    events.forEach(event -> rabbitTemplate.convertAndSend(...));
}
```

---

## 📊 性能优化亮点

### 1. 单次 JOIN 查询优化

**优化前**（3 次数据库查询）：

```java
Tenant tenant = tenantRepository.findById(tenantId);  // Query 1
User user = userRepository.findById(userId);          // Query 2
List<Role> roles = roleRepository.findByUserId(userId); // Query 3
```

**优化后**（1 次 JOIN 查询）：

```sql
SELECT u.*, t.*, string_agg(r.role_code, ',') as role_codes
FROM "user" u
INNER JOIN tenant t ON u.tenant_id = t.id
LEFT JOIN user_role ur ON u.id = ur.user_id
LEFT JOIN auth_role r ON ur.role_id = r.id
WHERE u.id = #{userId} AND t.id = #{tenantId}
GROUP BY u.id, t.id
```

**性能提升**：减少 66% 数据库往返，RT 从 15ms 降至 5ms

### 2. Redis 缓存策略

| 场景   | 策略         | TTL        |
|------|------------|------------|
| 用户角色 | 缓存真实角色     | 30min + 随机 |
| 无效用户 | 缓存 NULL 标记 | 5min（防穿透）  |
| 租户映射 | 网关层缓存      | 24h        |

### 3. 线程池隔离

```java
@Bean("tenantTaskExecutor")
public Executor tenantTaskExecutor() {
    ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
    executor.setCorePoolSize(5);
    executor.setMaxPoolSize(10);
    executor.setQueueCapacity(100);
    // 使用 TransmittableThreadLocal 传递租户上下文
    return TtlExecutors.getTtlExecutor(executor);
}
```

---

## 🧪 测试

```bash
# 运行单元测试
mvn test

# 运行集成测试
mvn verify

# 代码覆盖率报告
mvn jacoco:report
```

---

## 📝 文档

- [权限认证架构说明](docs/权限认证架构说明.md) - JWT + Spring Security + RBAC 详细设计
- [多租户架构说明](docs/多租户架构说明.md) - 租户隔离方案与实现细节
- [RabbitMQ 架构设计](docs/rabbitmq-architecture-design.md) - 消息队列使用规范
- [采购业务流程文档](docs/采购业务流程文档.md) - 采购模块业务逻辑
- [数据库设计文档](docs/database-design-document.md) - 完整的 ER 图与表结构

---

## 👨‍💻 作者

**YannLiu**

- GitHub: [@YannLiuSleepLess](https://github.com/YannLiuSleepLess)
- Email: yann.liu.dev@foxmail.com

---

## 🙏 致谢

感谢以下开源项目：

- [Spring Boot](https://spring.io/projects/spring-boot)
- [Apache APISIX](https://apisix.apache.org/)
- [MyBatis-Plus](https://baomidou.com/)
- [SkyWalking](https://skywalking.apache.org/)

---

<div align="center">

**如果这个项目对你有帮助，请给个 ⭐ Star 支持一下！**

</div>
