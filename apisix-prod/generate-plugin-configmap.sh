#!/bin/bash
# 将自定义插件打包到 K8s ConfigMap

cd "$(dirname "$0")"

kubectl create configmap apisix-plugins \
  --from-file=./plugins/tenant-id-conversion.lua \
  --from-file=./plugins/jwt-auth-verify.lua \
  -n lucky \
  --dry-run=client -o yaml > apisix-plugins-configmap.yaml

echo "ConfigMap 已生成: apisix-plugins-configmap.yaml"
echo "执行 kubectl apply -f apisix-plugins-configmap.yaml 部署"
