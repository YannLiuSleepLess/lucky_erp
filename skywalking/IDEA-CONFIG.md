# SkyWalking 集成指南

## 📋 目录结构

```
skywalking/
├── docker-compose.yml              # SkyWalking OAP + UI + ES
├── setup-agent.sh                  # Agent 安装脚本
├── start-with-skywalking.sh        # 微服务启动脚本
└── IDEA-CONFIG.md                  # IDEA 配置说明（本文件）
```

---

## 🚀 快速开始

### **1. 部署 SkyWalking OAP Server**

在 CentOS 服务器上执行：

```bash
cd /opt/apisix  # 或你的部署目录
mkdir -p skywalking
cd skywalking

# 上传 docker-compose.yml
# 然后启动
docker-compose up -d

# 查看状态
docker-compose ps

# 应该看到两个容器：
# skywalking-oap, skywalking-ui
# （ES 复用现有的，不会重复创建）
```

访问 SkyWalking UI: `http://<CentOS-IP>:8088`

---

#### **⚙️ ES 配置说明**

当前配置已根据你的环境优化：

```yaml
environment:
  # ES 容器名为 'es'，在 lucky-network 网络中
  SW_STORAGE_ES_CLUSTER_NODES: es:9200
```

**如果你的 ES 配置不同，请修改：**

```yaml
environment:
  # 情况1：ES 在同一 Docker 网络（当前配置）
  SW_STORAGE_ES_CLUSTER_NODES: es:9200
  
  # 情况2：ES 在宿主机
  # SW_STORAGE_ES_CLUSTER_NODES: host.docker.internal:9200
  
  # 情况3：ES 在其他机器
  # SW_STORAGE_ES_CLUSTER_NODES: 192.168.137.129:9200
```

同时修改 networks 配置：

```yaml
networks:
  your-network-name:  # 修改为你的 ES 所在网络
    external: true
    name: your-network-name
```

---

### **2. 安装 SkyWalking Agent**

在 **Windows 本地**（运行 Java 服务的机器）执行：

```powershell
# 使用 Git Bash 或 WSL
cd E:\study\SOLO-ERP_Cloud\erp_backend\skywalking

# 上传 setup-agent.sh 到 CentOS
scp setup-agent.sh root@192.168.137.129:/tmp/

# SSH 登录 CentOS
ssh root@192.168.137.129

# 执行安装脚本
bash /tmp/setup-agent.sh
```

Agent 会安装在 `/opt/skywalking-agent`

---

### **3. 启动微服务（带 SkyWalking）**

#### **方式一：使用启动脚本（推荐用于测试）**

```bash
# 在 Windows 上（使用 Git Bash）
cd E:\study\SOLO-ERP_Cloud\erp_backend\skywalking

# 先打包项目
mvn clean package -DskipTests

# 启动 auth-center 服务
bash start-with-skywalking.sh auth-center

# 启动其他服务
bash start-with-skywalking.sh basic-data
bash start-with-skywalking.sh purchase
```

#### **方式二：IDEA 中配置（推荐用于开发）**

见下方 "IDEA 配置" 章节

---

## 💻 IDEA 配置

### **方法一：修改 Run Configuration（每个服务单独配置）**

1. **打开 Run/Debug Configurations**
    - 点击右上角运行配置下拉框
    - 选择 "Edit Configurations..."

2. **添加 VM Options**
   ```
   -javaagent:C:\opt\skywalking-agent\skywalking-agent.jar
   -Dskywalking.agent.service_name=erp-auth-center
   -Dskywalking.collector.backend_service=192.168.137.129:11800
   -Dskywalking.logging.level=INFO
   ```

   **注意**：需要先将 Agent 从 CentOS 复制到 Windows 本地：
   ```powershell
   # 在 PowerShell 中执行
   scp -r root@192.168.137.129:/opt/skywalking-agent C:\opt\skywalking-agent
   ```

3. **为每个微服务创建独立的配置**
    - erp-auth-center: `service_name=erp-auth-center`
    - erp-basic-data: `service_name=erp-basic-data`
    - erp-purchase: `service_name=erp-purchase`
    - ...

---

### **方法二：使用 Environment Variables（更灵活）**

1. **在 Run Configuration 中添加环境变量**
   ```
   SW_AGENT_NAME=erp-auth-center
   SW_COLLECTOR_BACKEND_SERVICE=192.168.137.129:11800
   ```

2. **修改 VM Options**
   ```
   -javaagent:C:\opt\skywalking-agent\skywalking-agent.jar
   -Dskywalking.agent.service_name=${SW_AGENT_NAME}
   -Dskywalking.collector.backend_service=${SW_COLLECTOR_BACKEND_SERVICE}
   ```

---

### **方法三：使用 application.yml 配置（最简单）**

在每个微服务的 `application.yml` 中添加：

```yaml
# SkyWalking 配置
skywalking:
  agent:
    service-name: ${SW_AGENT_NAME:erp-service}
    collector:
      backend-service: ${SW_COLLECTOR_BACKEND_SERVICE:192.168.137.129:11800}
    logging:
      level: INFO
```

然后在 IDEA 的 Run Configuration 中只需添加：

```
-javaagent:C:\opt\skywalking-agent\skywalking-agent.jar
```

---

## 🔍 验证集成

### **1. 检查 Agent 日志**

启动服务后，查看 Agent 日志：

```bash
# Windows
type C:\opt\skywalking-agent\logs\skywalking-api.log

# Linux
tail -f /opt/skywalking-agent/logs/skywalking-api.log
```

应该看到类似输出：

```
INFO 2024-04-08 10:00:00 SkyWalking agent started successfully
INFO 2024-04-08 10:00:01 Connected to OAP server: 192.168.137.129:11800
```

---

### **2. 访问 SkyWalking UI**

浏览器打开: `http://192.168.137.129:8088`

1. **查看拓扑图**
    - 点击顶部菜单 "Topology"
    - 应该能看到所有微服务节点和调用关系

2. **查看追踪列表**
    - 点击 "Trace" 菜单
    - 可以看到所有请求的详细链路

3. **查看服务指标**
    - 点击 "Dashboard" 菜单
    - 查看 QPS、响应时间、错误率等

---

### **3. 测试链路追踪**

```bash
# 发起一个跨服务调用
curl -H "X-Tenant-Id: TENANT001" \
     -H "Authorization: Bearer <your-token>" \
     http://192.168.137.129:9080/api/purchase/orders

# 然后在 SkyWalking UI 中搜索这个请求
# 应该能看到完整的调用链：
# APISIX → erp-purchase → erp-basic-data (如果需要查询物料信息)
```

---

## 🔗 与现有日志系统集成

### **Logback 配置已自动适配**

你的 `logback-spring.xml` 已经修改为：

```xml
<pattern>%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] [%X{traceId:-%X{tid}}] %-5level %logger{36} - %msg%n</pattern>
```

**工作原理**：

- 优先使用 MDC 中的 `traceId`（你的 TraceIdFilter 设置）
- 如果没有，则使用 SkyWalking 的 `tid`（自动注入）
- 这样无论是否启用 SkyWalking，日志都能正常显示 traceId

### **日志示例**

```
2024-04-08 10:30:45.123 [http-nio-8081-exec-1] [a1b2c3d4e5f6g7h8] INFO  c.e.a.i.c.LoginController - 用户登录成功
                                                                 ↑
                                                            TraceId (16位)
```

在 SkyWalking UI 中搜索这个 TraceId，可以看到完整的调用链！

---

## ⚙️ 高级配置

### **1. 采样率调整**

编辑 `/opt/skywalking-agent/config/agent.config`:

```properties
# 100% 采样（默认）
agent.sample_n_per_3_secs=-1

# 每秒最多采样 10 个请求
agent.sample_n_per_3_secs=10

# 50% 采样
agent.sample_n_per_3_secs=5000
```

---

### **2. 忽略某些路径**

```properties
# 不追踪健康检查和监控接口
agent.ignore_path=/health,/actuator/**,/swagger/**
```

---

### **3. 收集 SQL 参数**

```properties
# 记录 SQL 参数（生产环境谨慎开启，可能泄露敏感数据）
plugin.mysql.trace_sql_parameters=true
```

---

### **4. 告警配置**

编辑 SkyWalking OAP 的告警规则：

```bash
# 进入 OAP 容器
docker exec -it skywalking-oap bash

# 编辑告警规则
vi config/alarm-settings.yml
```

示例规则：

```yaml
rules:
  # 服务响应时间超过 3 秒告警
  - name: service_resp_time_rule
    metrics-name: service_resp_time
    op: ">"
    threshold: 3000
    period: 10
    count: 3
    silence-period: 5
    message: 服务 {name} 响应时间超过 3 秒

  # 错误率超过 10% 告警
  - name: service_error_rate_rule
    metrics-name: service_error_rate
    op: ">"
    threshold: 10
    period: 10
    count: 3
    silence-period: 5
    message: 服务 {name} 错误率超过 10%
```

---

## 🐛 常见问题

### **Q1: Agent 连接失败**

**症状**：

```
ERROR SkyWalking agent connection failed
```

**解决**：

1. 检查 OAP Server 是否运行：`docker ps | grep oap`
2. 检查防火墙：确保端口 11800 开放
3. 检查网络连通性：`telnet 192.168.137.129 11800`

---

### **Q2: UI 中没有数据**

**解决**：

1. 等待 1-2 分钟（数据有延迟）
2. 检查 Agent 日志是否有错误
3. 确认发起了请求（没有请求就没有数据）
4. 检查 OAP 日志：`docker logs skywalking-oap`

---

### **Q3: TraceId 不一致**

**问题**：日志中的 TraceId 与 SkyWalking UI 中的不同

**原因**：你的 TraceIdFilter 生成了新的 TraceId，覆盖了 SkyWalking 的

**解决**：修改 `TraceIdFilter.java`，优先使用 SkyWalking 的 TraceId：

```java
@Override
public void doFilter(ServletRequest request, ...) {
    // 优先使用 SkyWalking 的 tid
    String traceId = org.apache.skywalking.apm.agent.core.context.TraceContext.getGlobalTraceId();
    
    if (traceId == null || traceId.isEmpty()) {
        // 如果没有 SkyWalking，使用原有的逻辑
        traceId = httpRequest.getHeader(LogConstant.HEADER_TRACE_ID);
        if (traceId == null || traceId.isEmpty()) {
            traceId = TraceIdContext.generateTraceId();
        }
    }
    
    TraceIdContext.setTraceId(traceId);
    httpResponse.setHeader(LogConstant.HEADER_TRACE_ID, traceId);
    
    chain.doFilter(request, response);
}
```

---

## 📊 SkyWalking 核心功能

### **1. 拓扑图 (Topology)**

- 可视化微服务调用关系
- 实时显示服务依赖
- 识别性能瓶颈

### **2. 链路追踪 (Trace)**

- 查看单个请求的完整调用链
- 分析每个 Span 的耗时
- 定位慢查询和异常

### **3. 服务指标 (Metrics)**

- QPS（每秒请求数）
- 平均响应时间
- 错误率
- P95/P99 延迟

### **4. 端点分析 (Endpoint)**

- 每个 API 接口的性能
- 最慢的接口排名
- 错误最多的接口

### **5. 数据库分析 (Database)**

- SQL 执行统计
- 慢查询检测
- 数据库调用热力图

### **6. 告警 (Alarm)**

- 响应时间超标告警
- 错误率超标告警
- 自定义告警规则

---

## 🎯 下一步建议

1. ✅ **部署 SkyWalking OAP**（已完成配置）
2. ✅ **安装 Agent**（提供脚本）
3. ✅ **配置 Logback**（已完成）
4. ⏭️ **启动服务并验证**
5. ⏭️ **配置告警规则**
6. ⏭️ **集成 Grafana（可选）**

---

## 📚 参考资料

- SkyWalking 官方文档: https://skywalking.apache.org/docs/
- Java Agent 配置: https://skywalking.apache.org/docs/java-agent/latest/readme/
- OAP 配置: https://skywalking.apache.org/docs/main/latest/en/setup/backend/backend-setup/

---

**有任何问题随时问我！** 😊
