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

## 🔄 更新部署方案

### 场景 1：仅修改了 Lua 插件代码（推荐）

当你修改了 `plugins/*.lua` 文件后，需要重新上传并重启 APISIX：

```bash
# === 在 Windows PowerShell 中执行 ===

# 1. 上传修改后的插件文件到服务器
scp E:\study\SOLO-ERP_Cloud\erp_backend\apisix\plugins\tenant-id-conversion.lua root@<centos-ip>:/opt/apisix/plugins/
scp E:\study\SOLO-ERP_Cloud\erp_backend\apisix\plugins\jwt-auth-verify.lua root@<centos-ip>:/opt/apisix/plugins/

# 如果修改了 config.yaml，也上传
scp E:\study\SOLO-ERP_Cloud\erp_backend\apisix\config.yaml root@<centos-ip>:/opt/apisix/
```

```bash
# === SSH 登录到 CentOS 执行 ===
ssh root@<centos-ip>

# 2. 进入部署目录
cd /opt/apisix

# 3. 重启 APISIX（使新插件生效）
docker-compose restart apisix

# 4. 等待启动完成（约 5-10 秒）
sleep 10

# 5. 验证容器状态
docker ps | grep apisix

# 6. 查看日志确认无错误
docker logs --tail 50 apisix

# 7. 测试健康检查
curl http://localhost:9080/apisix/admin/routes -H "X-API-KEY: edd1c9f034335f136f87ad84b625c8f1"
```

---

### 场景 2：修改了路由配置或 docker-compose.yml

```bash
# === 在 Windows PowerShell 中执行 ===

# 1. 上传修改后的配置文件
scp E:\study\SOLO-ERP_Cloud\erp_backend\apisix\setup-routes.sh root@<centos-ip>:/opt/apisix/
scp E:\study\SOLO-ERP_Cloud\erp_backend\apisix\docker-compose.yml root@<centos-ip>:/opt/apisix/
```

```bash
# === SSH 登录到 CentOS 执行 ===
ssh root@<centos-ip>
cd /opt/apisix

# 2. 赋予执行权限
chmod +x setup-routes.sh

# 3. 完全重建容器（适用于修改 docker-compose.yml）
docker-compose down
docker-compose up -d

# 4. 等待所有服务启动
sleep 15

# 5. 验证路由配置（etcd已持久化，无需重新配置）
curl http://localhost:9080/apisix/admin/routes -H "X-API-KEY: edd1c9f034335f136f87ad84b625c8f1" | jq '.list | length'
# 应该返回路由数量（例如：10）
```

---

### 场景 3：完整更新流程（最稳妥）

```bash
# === 在 Windows PowerShell 中执行 ===

# 1. 上传整个 apisix 文件夹
scp -r E:\study\SOLO-ERP_Cloud\erp_backend\apisix\* root@<centos-ip>:/opt/apisix/
```

```bash
# === SSH 登录到 CentOS 执行 ===
ssh root@<centos-ip>
cd /opt/apisix

# 2. 赋予执行权限
chmod +x install.sh deploy-centos.sh setup-routes.sh

# 3. 停止所有服务
docker-compose down

# 4. 重新启动
docker-compose up -d

# 5. 等待服务启动
sleep 15

# 6. 检查容器状态
docker-compose ps

# 7. 验证路由配置（etcd已持久化，无需重新配置）
echo "=== 路由数量 ==="
curl -s http://localhost:9080/apisix/admin/routes -H "X-API-KEY: edd1c9f034335f136f87ad84b625c8f1" | jq '.list | length'

echo "=== 测试租户转换 ==="
curl -H "X-Tenant-Id: TENANT001" http://localhost:9080/api/purchase/orders
```

---

### ⚠️ 重要提示

1. **路由配置已持久化**：APISIX 的路由配置存储在 etcd 中，且 etcd 数据已挂载到宿主机 `/home/lucky/apisix/etcd`，理论上重启容器后路由配置**不会丢失**。

2. **但建议始终重新配置路由**：如果修改了 `setup-routes.sh` 中的路由定义（如 upstream 地址、插件配置等），必须重新执行 `bash setup-routes.sh` 才能使变更生效。为确保一致性，建议在完整更新后都执行一次路由配置。

3. **插件代码立即生效**：修改 `.lua` 文件后，只需 `docker-compose restart apisix` 即可生效，无需重新配置路由。

4. **检查日志**：每次更新后务必查看日志，确认没有语法错误：
   ```bash
   docker logs --tail 100 apisix | grep -i error
   ```

5. **备份配置**：在生产环境更新前，建议备份当前配置：
   ```bash
   # 备份路由配置
   curl -s http://localhost:9080/apisix/admin/routes -H "X-API-KEY: edd1c9f034335f136f87ad84b625c8f1" > routes-backup.json
   
   # 备份上游配置
   curl -s http://localhost:9080/apisix/admin/upstreams -H "X-API-KEY: edd1c9f034335f136f87ad84b625c8f1" > upstreams-backup.json
   ```

6. **何时必须重新配置路由**：
   - 修改了 `setup-routes.sh` 中的路由定义
   - 手动删除了 etcd 数据目录：`rm -rf /home/lucky/apisix/etcd/*`
   - 执行了带卷删除：`docker-compose down -v`
   - 迁移到新服务器
   - 发现路由配置未生效时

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
