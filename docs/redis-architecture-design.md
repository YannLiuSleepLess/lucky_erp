# ERP 系统 Redis 架构设计文档

## 📋 目录

- [1. 概述](#1-概述)
- [2. 技术选型](#2-技术选型)
- [3. 架构设计](#3-架构设计)
- [4. 使用场景](#4-使用场景)
- [5. Key 设计规范](#5-key-设计规范)
- [6. 高可用策略](#6-高可用策略)
- [7. 监控告警](#7-监控告警)
- [8. 配置说明](#8-配置说明)

---

## 1. 概述

### 1.1 设计目标

ERP 系统采用 **Redis** 作为分布式缓存和原子操作存储，主要服务于以下场景：

- **验证码管理**：图形验证码的存储与校验
- **登录防刷**：限制同一账号的登录失败次数
- **权限缓存**：用户权限信息的快速读取
- **业务单号生成**：保证分布式环境下的全局唯一性和有序性
- **租户 ID 转换**：APISIX 网关层的租户映射缓存

### 1.2 核心原则

✅ **统一封装**：所有 Redis 操作通过 `RedisService` 接口访问  
✅ **DDD 分层**：业务服务通过 Repository 模式间接使用 Redis  
✅ **降级保护**：关键功能（如单号生成）具备降级方案  
✅ **防穿透/防雪崩**：缓存空值、随机过期时间  

---

## 2. 技术选型

### 2.1 技术栈

| 组件 | 版本 | 说明 |
|------|------|------|
| **Redis** | 6.x+ | 开源内存数据库 |
| **Redisson** | 3.27.0 | Java Redis 客户端，提供分布式锁、限流器等高级功能 |
| **Spring Data Redis** | Spring Boot 3.x | Spring 官方 Redis 支持 |

### 2.2 为什么选择 Redisson？

相比原生 Spring Data Redis，Redisson 提供了：

- ✅ **分布式锁**：`RLock`，支持可重入、公平锁、读写锁
- ✅ **限流器**：`RRateLimiter`，基于令牌桶算法
- ✅ **原子操作**：`RAtomicLong`、`RAtomicDouble`
- ✅ **更友好的 API**：链式调用、异步支持
- ✅ **连接池管理**：自动优化连接复用

---

## 3. 架构设计

### 3.1 整体架构图

```
┌─────────────────────────────────────────────────────────┐
│                    APISIX Gateway                        │
│  ┌──────────────────────────────────────────────┐      │
│  │  tenant-id-conversion.lua (Lua Plugin)       │      │
│  │  - 从 Redis 读取租户映射 (tenant:id:custom:*) │      │
│  └──────────────────────────────────────────────┘      │
└─────────────────────────────────────────────────────────┘
                          ↓ HTTP Request
┌─────────────────────────────────────────────────────────┐
│                  Microservices Layer                     │
│                                                         │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐ │
│  │ erp-auth     │  │ erp-purchase │  │ erp-sale     │ │
│  │ -captcha    │  │ -order no    │  │ -order no    │ │
│  │ -login fail │  │              │  │              │ │
│  │ -perm cache │  │              │  │              │ │
│  └──────────────┘  └──────────────┘  └──────────────┘ │
│                                                         │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐ │
│  │ erp-inventory│  │ erp-finance  │  │erp-basic-data│ │
│  │ -in/out no  │  │ -payment no  │  │ (future use) │ │
│  │              │  │ -receipt no  │  │              │ │
│  └──────────────┘  └──────────────┘  └──────────────┘ │
└─────────────────────────────────────────────────────────┘
                          ↓
┌─────────────────────────────────────────────────────────┐
│                   erp-common Module                      │
│  ┌────────────────────────────────────────────┐        │
│  │  RedisService (Interface)                  │        │
│  │  - set/get/delete                          │        │
│  │  - increment                               │        │
│  │  - distributed lock                        │        │
│  │  - rate limiter                            │        │
│  │  - hash operations                         │        │
│  └────────────────────────────────────────────┘        │
│  ┌────────────────────────────────────────────┐        │
│  │  RedissonRedisService (Implementation)     │        │
│  │  - 基于 RedissonClient 实现                │        │
│  └────────────────────────────────────────────┘        │
│  ┌────────────────────────────────────────────┐        │
│  │  BusinessNoGenerator                       │        │
│  │  - generatePurchaseOrderNo()               │        │
│  │  - generateSaleOrderNo()                   │        │
│  │  - generateCollectionNo() ...              │        │
│  │  - 降级策略: UUID fallback                 │        │
│  └────────────────────────────────────────────┘        │
└─────────────────────────────────────────────────────────┘
                          ↓
┌─────────────────────────────────────────────────────────┐
│                   Redis Server                           │
│  Host: 192.168.137.129                                  │
│  Port: 6379                                             │
│  Database: 0                                            │
└─────────────────────────────────────────────────────────┘
```

### 3.2 DDD 分层架构

```
┌─────────────────────────────────────────────┐
│         Application Layer (应用层)           │
│  LoginAppService                            │
│  CaptchaAppService                          │
│  AccountsReceivableAppService               │
│  - 注入 Repository 接口                      │
│  - 不直接依赖 RedisService                   │
└─────────────────────────────────────────────┘
            ↓ depends on
┌─────────────────────────────────────────────┐
│          Domain Layer (领域层)               │
│  CaptchaRepository (interface)              │
│  LoginAttemptRepository (interface)         │
│  UserAuthCacheRepository (interface)        │
│  - 定义业务语义的仓储接口                     │
└─────────────────────────────────────────────┘
            ↓ implements
┌─────────────────────────────────────────────┐
│     Infrastructure Layer (基础设施层)        │
│  RedisCaptchaRepository                     │
│  RedisLoginAttemptRepository                │
│  RedisUserAuthCacheRepository               │
│  - 注入 RedisService                         │
│  - 将通用 Redis 能力适配为业务仓储            │
└─────────────────────────────────────────────┘
            ↓ uses
┌─────────────────────────────────────────────┐
│        Common Layer (公共模块)               │
│  RedisService (interface)                   │
│  RedissonRedisService (impl)                │
│  BusinessNoGenerator                        │
│  - 封装通用 Redis 操作                       │
│  - 提供业务工具类（单号生成）                 │
└─────────────────────────────────────────────┘
```

---

## 4. 使用场景

### 4.1 验证码管理（erp-auth-center）

#### 4.1.1 业务流程

```
1. 前端请求生成验证码 → CaptchaController.generate()
2. CaptchaAppService 检查 IP 限流
3. 生成验证码图片和文本
4. 通过 CaptchaRepository 存储到 Redis（5分钟过期）
5. 返回 Base64 图片和 captchaId
6. 用户登录时提交 captchaId + code
7. 从 Redis 获取并校验，校验成功后删除
```

#### 4.1.2 Redis Key 设计

| Key | 格式 | TTL | 说明 |
|-----|------|-----|------|
| 验证码 | `captcha:{captchaId}` | 300s | 存储验证码文本 |
| IP 限流 | `captcha:rate:{clientIp}` | 60s | 记录 IP 访问次数 |

#### 4.1.3 代码示例

```java
// Repository 接口（领域层）
public interface CaptchaRepository {
    void saveCaptcha(String captchaId, String code, long expireSeconds);
    Optional<String> getCaptcha(String captchaId);
    void deleteCaptcha(String captchaId);
    boolean isRateLimited(String clientIp, int maxCount, long windowSeconds);
    void incrementRateLimit(String clientIp, long windowSeconds);
}

// Repository 实现（基础设施层）
@Repository
@RequiredArgsConstructor
public class RedisCaptchaRepository implements CaptchaRepository {
    private static final String CAPTCHA_KEY_PREFIX = "captcha:";
    private static final String RATE_LIMIT_KEY_PREFIX = "captcha:rate:";
    
    private final RedisService redisService;
    
    @Override
    public void saveCaptcha(String captchaId, String code, long expireSeconds) {
        String redisKey = CAPTCHA_KEY_PREFIX + captchaId;
        redisService.set(redisKey, code, expireSeconds);
    }
    
    @Override
    public Optional<String> getCaptcha(String captchaId) {
        return redisService.get(CAPTCHA_KEY_PREFIX + captchaId);
    }
}
```

---

### 4.2 登录防刷（erp-auth-center）

#### 4.2.1 业务流程

```
1. 用户登录失败 → LoginAppService.recordLoginFail()
2. 通过 LoginAttemptRepository 递增失败计数
3. 首次失败时设置过期时间（锁定窗口）
4. 下次登录前检查失败次数
5. 超过阈值则拒绝登录
6. 登录成功后清除计数
```

#### 4.2.2 Redis Key 设计

| Key | 格式 | TTL | 说明 |
|-----|------|-----|------|
| 登录失败计数 | `login:fail:{account}` | 600s | 记录账号失败次数 |

#### 4.2.3 代码示例

```java
// Repository 接口
public interface LoginAttemptRepository {
    int getFailCount(String account);
    void recordFail(String account, long lockSeconds);
    void clearFailCount(String account);
}

// Repository 实现
@Repository
@RequiredArgsConstructor
public class RedisLoginAttemptRepository implements LoginAttemptRepository {
    private static final String LOGIN_FAIL_KEY_PREFIX = "login:fail:";
    private final RedisService redisService;
    
    @Override
    public void recordFail(String account, long lockSeconds) {
        String failKey = LOGIN_FAIL_KEY_PREFIX + account;
        // 首次失败时初始化
        if (!redisService.exists(failKey)) {
            redisService.set(failKey, "0", lockSeconds);
        }
        // 原子递增
        redisService.increment(failKey);
    }
}
```

---

### 4.3 用户权限缓存（erp-auth-center）

#### 4.3.1 业务流程

```
1. 用户登录成功 → SecurityConfig 解析权限
2. 通过 UserAuthCacheRepository 缓存权限列表
3. 后续请求从缓存读取权限（避免频繁查询数据库）
4. 缓存过期时间：30分钟 + 随机值（防雪崩）
5. 用户登出或权限变更时清除缓存
```

#### 4.3.2 Redis Key 设计

| Key | 格式 | TTL | 说明 |
|-----|------|-----|------|
| 用户权限 | `auth:user:permissions:{userId}:{tenantId}` | 1800s + random | 存储权限标识列表（逗号分隔） |

#### 4.3.3 防穿透策略

```java
@Override
public void cacheNullValue(Long userId, Long tenantId, long expireMinutes) {
    String key = buildPermissionsKey(userId, tenantId);
    // 缓存特殊标记 "NULL"，防止频繁查询不存在的数据
    redisService.set(key, "NULL", TimeUnit.MINUTES.toSeconds(expireMinutes));
}
```

---

### 4.4 业务单号生成（erp-common）

#### 4.4.1 业务流程

```
1. 业务服务调用 BusinessNoGenerator.generateXXXNo()
2. 构建 Redis Key: biz:no:{prefix}:{yyyyMMdd}
3. 执行原子自增操作 increment()
4. 首次创建时设置过期时间（2天）
5. 格式化单号：{prefix}{yyyyMMdd}{序列号(4位)}
6. 如果 Redis 异常，降级使用 UUID 方案
```

#### 4.4.2 Redis Key 设计

| Key | 格式 | TTL | 说明 |
|-----|------|-----|------|
| 单号序列 | `biz:no:{prefix}:{yyyyMMdd}` | 2天 | 每日自增计数器 |

**支持的前缀：**

| 前缀 | 业务类型 | 示例 |
|------|---------|------|
| PA | 采购申请 | PA202605010001 |
| PO | 采购订单 | PO202605010001 |
| PI | 采购入库 | PI202605010001 |
| SQ | 销售报价 | SQ202605010001 |
| SO | 销售订单/出库 | SO202605010001 |
| IN | 库存入库 | IN202605010001 |
| OUT | 库存出库 | OUT202605010001 |
| CR | 收款记录 | CR202605010001 |

#### 4.4.3 降级策略

```java
private String generateBusinessNoWithRedis(String prefix) {
    String dateStr = LocalDate.now().format(DATE_FORMATTER);
    String key = REDIS_KEY_PREFIX + prefix + ":" + dateStr;
    
    try {
        // Redis 原子自增
        Long sequence = redisService.increment(key);
        
        // 首次创建时设置过期时间
        if (sequence == 1) {
            redisService.expire(key, SEQUENCE_EXPIRE_DAYS * 24 * 3600);
        }
        
        // 格式化单号
        return prefix + dateStr + String.format("%04d", sequence);
        
    } catch (Exception e) {
        log.error("Redis生成单号异常，降级使用UUID方案，prefix: {}", prefix, e);
        String fallbackNo = generateBusinessNoWithUUID(prefix);
        log.warn("⚠️ 使用降级单号方案，请检查Redis服务状态！降级单号: {}", fallbackNo);
        return fallbackNo; // 降级：前缀 + 时间戳 + UUID后8位
    }
}
```

**降级单号格式：** `AR1777550478248CECFE5E9`  
**正常单号格式：** `AR202605010001`

---

### 4.5 租户 ID 转换（APISIX 网关）

#### 4.5.1 业务流程

```
1. 客户端请求携带 X-Tenant-Id（自定义ID，如 "tenant_001"）
2. APISIX Lua 插件拦截请求
3. 尝试从 Redis 读取缓存：tenant:id:custom:{customId}
4. 缓存命中 → 修改请求头为 Long 型 tenantId
5. 缓存未命中 → 调用 auth-center 服务查询
6. 查询结果写入 Redis（TTL 24小时）
7. 修改请求头继续转发
```

#### 4.5.2 Redis Key 设计

| Key | 格式 | TTL | 说明 |
|-----|------|-----|------|
| 租户映射 | `tenant:id:custom:{customId}` | 86400s | 自定义ID → Long型ID映射 |

#### 4.5.3 Lua 代码片段

```lua
-- 从 Redis 缓存获取 tenant_id
get_tenant_id_from_cache = function(conf, tenant_custom_id)
    local red = redis:new()
    red:set_timeout(1000)
    
    local ok, err = red:connect(conf.redis_host, conf.redis_port)
    if not ok then
        core.log.error("Redis 连接失败: ", err)
        return nil
    end
    
    local cache_key = "tenant:id:custom:" .. tenant_custom_id
    local tenant_id, err = red:get(cache_key)
    
    red:close()
    
    if err or not tenant_id or tenant_id == ngx.null then
        return nil
    end
    
    return tonumber(tenant_id)
end
```

---

## 5. Key 设计规范

### 5.1 命名规范

```
{module}:{business}:{identifier}
```

**示例：**
- `captcha:a1b2c3d4-e5f6-...`
- `login:fail:admin`
- `auth:user:permissions:1001:1`
- `biz:no:PO:20260501`
- `tenant:id:custom:tenant_001`

### 5.2 最佳实践

✅ **使用冒号分隔**：便于 Redis CLI 查看和管理  
✅ **添加模块前缀**：避免不同业务 Key 冲突  
✅ **控制 Key 长度**：不超过 128 字符  
✅ **统一小写**：提高可读性  

---

## 6. 高可用策略

### 6.1 降级机制

| 场景 | 降级方案 | 影响 |
|------|---------|------|
| 单号生成失败 | UUID 降级 | 单号格式不统一，但保证可用性 |
| 验证码存储失败 | 抛出异常 | 用户无法获取验证码，需重试 |
| 权限缓存失败 | 直接查库 | 性能下降，但不影响功能 |
| 租户映射缓存失败 | 实时查询 auth-center | 响应延迟增加 |

### 6.2 缓存过期策略

- **固定过期**：验证码 5min、登录失败计数 10min
- **随机过期**：权限缓存 30min + 0~5min 随机（防雪崩）
- **按天过期**：单号序列 2天（跨天边界保护）

### 6.3 防穿透策略

```java
// 查询结果为空时，缓存空值
if (permissions.isEmpty()) {
    userAuthCacheRepository.cacheNullValue(userId, tenantId, 10);
}
```

---

## 7. 监控告警

### 7.1 关键指标

| 指标 | 阈值 | 说明 |
|------|------|------|
| Redis 连接数 | > 80% | 连接池使用率 |
| 内存使用率 | > 75% | 触发淘汰策略预警 |
| Key 命中率 | < 90% | 缓存效率低 |
| 降级日志频率 | > 1次/min | Redis 不稳定 |

### 7.2 日志监控

**降级告警关键字：**
```
⚠️ 使用降级单号方案，请检查Redis服务状态！
```

**建议配置：**
- ELK / Loki 日志聚合
- Prometheus + Grafana 监控面板
- 钉钉/企业微信告警通知

---

## 8. 配置说明

### 8.1 父 POM 依赖管理

```xml
<!-- pom.xml -->
<properties>
    <redisson.version>3.27.0</redisson.version>
</properties>

<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.redisson</groupId>
            <artifactId>redisson-spring-boot-starter</artifactId>
            <version>${redisson.version}</version>
        </dependency>
    </dependencies>
</dependencyManagement>
```

### 8.2 子模块依赖引用

```xml
<!-- erp-common/pom.xml -->
<dependencies>
    <!-- Redisson（无版本号，从父 POM 继承） -->
    <dependency>
        <groupId>org.redisson</groupId>
        <artifactId>redisson-spring-boot-starter</artifactId>
    </dependency>
</dependencies>
```

### 8.3 应用配置

```yaml
# application.yml
spring:
  data:
    redis:
      host: 192.168.137.129
      port: 6379
      database: 0
      # password: your_password  # 如有密码则配置
      timeout: 3000ms
      lettuce:
        pool:
          max-active: 20
          max-idle: 10
          min-idle: 5
          max-wait: 3000ms
```

### 8.4 已配置的服务

| 服务 | 配置文件 | 状态 |
|------|---------|------|
| erp-auth-center | application.yml | ✅ |
| erp-basic-data | application.yml | ✅ |
| erp-purchase | application.yml | ✅ |
| erp-sale | application.yml | ✅ |
| erp-inventory | application.yml | ✅ |
| erp-finance | application.yml | ✅ |

---

## 附录 A：RedisService 接口完整定义

```java
public interface RedisService {
    // 基础 KV 操作
    void set(String key, String value, long expireSeconds);
    Optional<String> get(String key);
    boolean delete(String key);
    boolean exists(String key);
    void expire(String key, long expireSeconds);
    
    // 数值操作
    Long increment(String key, long delta);
    Long increment(String key);
    
    // 分布式锁
    RLock getLock(String lockKey);
    boolean tryLock(String lockKey, long waitTime, long leaseTime);
    void unlock(String lockKey);
    
    // 限流器
    RRateLimiter getRateLimiter(String rateLimiterKey);
    boolean tryAcquire(String rateLimiterKey, int permits);
    
    // Hash 操作
    void hSet(String key, String hashKey, String value);
    Optional<String> hGet(String key, String hashKey);
    Long hDelete(String key, String... hashKeys);
    
    // 批量操作
    Long deleteByPattern(String pattern);
}
```

---

## 附录 B：常见问题

### Q1：为什么不在应用层直接使用 StringRedisTemplate？

**A：** 违反 DDD 分层原则。应用层应依赖领域层的 Repository 接口，而不是具体的技术实现。这样便于：
- 单元测试时 Mock Repository
- 未来切换存储引擎（如从 Redis 切换到 Memcached）
- 业务逻辑与技术实现解耦

### Q2：降级策略会影响单号的唯一性吗？

**A：** UUID 降级方案是概率唯一，极端情况下可能重复。但在实际生产中：
- Redis 故障概率极低（配合哨兵/集群可达 99.99% 可用）
- 降级是临时措施，运维会快速修复 Redis
- 如需强唯一性，可在数据库层加唯一索引兜底

### Q3：如何评估 Redis 容量需求？

**A：** 根据当前使用情况估算：
- 验证码：假设峰值 100次/min，每个 Key 100字节，5min 过期 → ~50KB
- 登录失败计数：假设 1000个活跃用户，每个 Key 50字节，10min 过期 → ~50KB
- 权限缓存：假设 5000个用户，每个 Key 500字节，30min 过期 → ~2.5MB
- 单号序列：每天 10种前缀 × 100字节 × 2天 → ~2KB
- 租户映射：假设 100个租户，每个 Key 100字节，24h 过期 → ~10KB

**总计：** < 5MB，非常轻量。生产环境建议分配 1GB+ 内存以应对增长。

---

**文档版本：** v1.0  
**最后更新：** 2026-05-01  
**维护团队：** ERP 开发团队
