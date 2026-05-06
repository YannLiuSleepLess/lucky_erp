# APISIX 生产环境 K8s 部署指南

## 部署步骤

### 1. 生成插件 ConfigMap
```bash
cd apisix-prod
./generate-plugin-configmap.sh
kubectl apply -f apisix-plugins-configmap.yaml
```

### 2. 部署 APISIX
```bash
kubectl apply -f apisix-configmap.yaml
kubectl apply -f apisix-deployment.yaml
```

### 3. 验证部署
```bash
kubectl get pod -n lucky -l app=apisix
kubectl logs -n lucky -l app=apisix
```

### 4. 配置路由
进入 APISIX Pod 执行路由脚本：
```bash
kubectl exec -it -n lucky <apisix-pod-name> -- bash
# 在 Pod 内执行
curl http://localhost:9180/apisix/admin/routes/erp-auth -X PUT \
  -H "X-API-KEY: edd1c9f034335f136f87ad84b625c8f1" \
  -d @/tmp/route-erp-auth.json
```

或者从外部访问 Admin API（NodePort 30180）：
```bash
./setup-routes.sh
```

### 5. 访问网关
```
http://<K8s节点IP>:30080/api/auth/...
```

## 架构说明

- **APISIX 端口**：
  - 9080 (HTTP) -> NodePort 30080
  - 9180 (Admin) -> NodePort 30180

- **上游服务**：指向 K8s Service DNS
  - `erp-auth.lucky.svc.cluster.local:8081`
  - `erp-basic.lucky.svc.cluster.local:8082`
  - ...

- **自定义插件**：通过 InitContainer 从 ConfigMap 复制到容器

## 注意事项

1. Redis 地址已改为 `luckyredis.lucky.svc.cluster.local`
2. etcd 使用默认端口 2379（需要在 K8s 中部署 etcd）
3. 自定义插件需要重新生成 ConfigMap 后重启 APISIX
