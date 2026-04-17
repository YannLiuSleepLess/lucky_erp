# APISIX 部署说明

## 📐 架构说明

```
┌─────────────────────────────────────┐
│  CentOS 虚拟机 (Docker)              │
│  ┌───────────────────────────────┐  │
│  │  Docker Containers            │  │
│  │  - APISIX Gateway (9080)     │  │
│  │  - Redis (6379)              │  │
│  │  - etcd (2379)               │  │
│  └───────────────────────────────┘  │
└─────────────────────────────────────┘
           ↑ 通过 host.docker.internal 访问
           │
┌─────────────────────────────────────┐
│  Windows 本地主机 (VMNet8)           │
│  IP: 192.168.137.1                  │
│  - erp-auth-center (:8081)         │
│  - erp-basic-data (:8082)          │
│  - erp-purchase (:8083)            │
│  - erp-sale (:8084)                │
│  - erp-inventory (:8085)           │
│  - erp-finance (:8086)             │
└─────────────────────────────────────┘
```

---

## 🔧 部署步骤

### 步骤 1：上传文件到 CentOS

将 `apisix` 文件夹上传到 CentOS 的 `/opt/` 目录：

```bash
# 在 Windows PowerShell 中执行
scp -r apisix/ root@<centos-ip>:/opt/
```

### 步骤 2：配置 Windows 防火墙

在 **Windows** 上开放后端服务端口（管理员权限）：

```powershell
# 开放 auth-center 端口
New-NetFirewallRule -DisplayName "ERP Auth Center" -Direction Inbound -LocalPort 8081 -Protocol TCP -Action Allow

# 开放 basic-data 端口
New-NetFirewallRule -DisplayName "ERP Basic Data" -Direction Inbound -LocalPort 8082 -Protocol TCP -Action Allow

# 开放 purchase 端口
New-NetFirewallRule -DisplayName "ERP Purchase" -Direction Inbound -LocalPort 8083 -Protocol TCP -Action Allow

# 开放 sale 端口
New-NetFirewallRule -DisplayName "ERP Sale" -Direction Inbound -LocalPort 8084 -Protocol TCP -Action Allow

# 开放 inventory 端口
New-NetFirewallRule -DisplayName "ERP Inventory" -Direction Inbound -LocalPort 8085 -Protocol TCP -Action Allow

# 开放 finance 端口
New-NetFirewallRule -DisplayName "ERP Finance" -Direction Inbound -LocalPort 8086 -Protocol TCP -Action Allow
```

### 步骤 3：配置后端服务

确保 Java 服务的 `application.yml` 中绑定到 `0.0.0.0`：

```yaml
server:
  address: 0.0.0.0  # ✅ 必须！不要使用 localhost 或 127.0.0.1
  port: 8081
```

### 步骤 4：在 CentOS 上部署

```bash
# SSH 登录到 CentOS
ssh root@<centos-ip>

# 进入部署目录
cd /opt/apisix

# 赋予执行权限
chmod +x install.sh deploy-centos.sh setup-routes.sh

# 一键部署
bash install.sh
```

---

## ✅ 验证部署

### 1. 检查容器状态

```bash
docker ps

# 应该看到：
# apisix, redis, etcd
```

### 2. 测试网络连通性

在 **CentOS** 上测试能否访问 Windows 服务：

```bash
# 测试 auth-center
curl http://host.docker.internal:8081/actuator/health

# 应该返回：{"status":"UP"}
```

### 3. 测试租户ID转换

从 **CentOS** 执行：

```bash
curl -H "X-Tenant-Id: TENANT001" \
  http://localhost:9080/api/purchase/orders
```

查看 APISIX 日志：

```bash
docker logs -f apisix | grep "tenant-id-conversion"

# 应该看到：
# 缓存未命中，查询认证服务 - customId: TENANT001
# 租户ID转换完成 - customId: TENANT001, tenantId: 123456
```

---

## ⚠️ 常见问题

### Q1: CentOS 无法访问 Windows 服务

**症状**：

```bash
curl http://host.docker.internal:8081
# curl: (7) Failed to connect to host.docker.internal port 8081: Connection refused
```

**解决**：

1. 确认 Windows 防火墙已开放端口
2. 确认 Java 服务绑定到 `0.0.0.0`
3. 测试 Windows 本机访问：`curl http://localhost:8081`
4. 确认 VMNet8 网络连接正常

---

### Q2: APISIX 返回 502 Bad Gateway

**症状**：

```bash
curl -H "X-Tenant-Id: TENANT001" http://centos-ip:9080/api/purchase/orders
# {"error_msg":"502 Bad Gateway"}
```

**解决**：

1. 检查 `setup-routes.sh` 中的 `WINDOWS_HOST_IP` 是否为 `host.docker.internal`
2. 重新运行 `bash setup-routes.sh`
3. 查看 APISIX 错误日志：`docker logs apisix`

---

### Q3: 租户查询失败

**症状**：

```json
{"code":403,"message":"租户不存在或已被禁用"}
```

**解决**：

1. 检查 `auth_service_url` 配置是否正确
2. 测试直接访问 auth-center：
   ```bash
   curl http://host.docker.internal:8081/api/auth/tenant/code/TENANT001
   ```
3. 确认租户数据已创建

---

### Q4: Redis 连接失败

**症状**：

```
Redis 连接失败: Connection refused
```

**解决**：

```bash
# 检查 Redis 是否运行
docker ps | grep redis

# 重启 Redis
docker-compose restart redis
```

---

## 🔍 管理命令

```bash
cd /opt/apisix

# 查看容器状态
docker-compose ps

# 查看日志
docker-compose logs -f apisix

# 重启服务
docker-compose restart

# 停止服务
docker-compose down

# 重新启动
docker-compose up -d
```

---

## 📝 配置清单

部署前请确认：

- [ ] Windows 防火墙已开放 8081/8082/8083/8084/8085/8086 端口
- [ ] Java 服务绑定到 `0.0.0.0`
- [ ] CentOS 可以 ping 通 Windows (192.168.137.1)
- [ ] CentOS 可以 curl 访问 Windows 服务
- [ ] `setup-routes.sh` 中的 `WINDOWS_HOST_IP` 为 `host.docker.internal`

---

## 🚀 快速开始

```bash
# 1. 上传文件到 CentOS
scp -r apisix/ root@<centos-ip>:/opt/

# 2. SSH 登录到 CentOS
ssh root@<centos-ip>

# 3. 部署
cd /opt/apisix
chmod +x install.sh
bash install.sh

# 4. 测试
curl -H "X-Tenant-Id: TENANT001" http://localhost:9080/api/purchase/orders
```

---

**最后更新**: 2026-04-08
